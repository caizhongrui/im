package com.im.openapi.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.im.common.result.Result;
import com.im.common.result.ResultCode;
import com.im.openapi.entity.OAuthAccessToken;
import com.im.openapi.service.ApiLogService;
import com.im.openapi.service.OAuthService;
import com.im.openapi.service.RateLimitService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * API 鉴权过滤器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ApiAuthFilter extends OncePerRequestFilter {

    private final OAuthService oAuthService;
    private final RateLimitService rateLimitService;
    private final ApiLogService apiLogService;
    private final ObjectMapper objectMapper;

    // 开放 API 路径前缀
    private static final String OPEN_API_PREFIX = "/open/api/";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String path = request.getRequestURI();

        // 只处理开放 API 请求
        if (!path.startsWith(OPEN_API_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        long startTime = System.currentTimeMillis();
        String clientId = null;
        Long userId = null;

        try {
            // 提取访问令牌
            String accessToken = extractAccessToken(request);
            if (accessToken == null) {
                writeError(response, ResultCode.UNAUTHORIZED, "缺少访问令牌");
                return;
            }

            // 验证令牌
            OAuthAccessToken token = oAuthService.validateToken(accessToken);
            clientId = token.getClientId();
            userId = token.getUserId();

            // 检查限流
            if (!rateLimitService.isAllowed(clientId)) {
                writeError(response, ResultCode.TOO_MANY_REQUESTS, "请求过于频繁，请稍后重试");
                logApiCall(clientId, userId, request, 429, startTime);
                return;
            }

            // 检查配额
            if (!rateLimitService.tryAcquire(clientId, "DAILY")) {
                writeError(response, ResultCode.QUOTA_EXCEEDED, "API 调用配额已用完");
                logApiCall(clientId, userId, request, 429, startTime);
                return;
            }

            // 将令牌信息放入请求属性，供后续使用
            request.setAttribute("oauth_token", token);
            request.setAttribute("oauth_client_id", clientId);
            request.setAttribute("oauth_user_id", userId);
            request.setAttribute("oauth_scope", token.getScope());

            // 继续处理请求
            filterChain.doFilter(request, response);

            // 记录成功的 API 调用
            logApiCall(clientId, userId, request, response.getStatus(), startTime);

        } catch (Exception e) {
            log.error("API 鉴权失败: path={}, error={}", path, e.getMessage());
            writeError(response, ResultCode.UNAUTHORIZED, e.getMessage());
            logApiCall(clientId, userId, request, 401, startTime);
        }
    }

    /**
     * 提取访问令牌
     */
    private String extractAccessToken(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            return authorization.substring(7);
        }
        // 也支持从查询参数获取
        return request.getParameter("access_token");
    }

    /**
     * 写入错误响应
     */
    private void writeError(HttpServletResponse response, ResultCode resultCode, String message)
            throws IOException {
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.setStatus(resultCode.getHttpStatus());

        Result<?> result = Result.fail(resultCode, message);
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }

    /**
     * 记录 API 调用日志
     */
    private void logApiCall(String clientId, Long userId, HttpServletRequest request,
                            int responseCode, long startTime) {
        if (clientId == null) {
            return;
        }

        int responseTime = (int) (System.currentTimeMillis() - startTime);
        String ipAddress = getClientIp(request);
        String userAgent = request.getHeader("User-Agent");

        apiLogService.logApiCallAsync(
                clientId,
                userId,
                request.getRequestURI(),
                request.getMethod(),
                request.getQueryString(),
                responseCode,
                responseTime,
                ipAddress,
                userAgent
        );
    }

    /**
     * 获取客户端 IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个代理时取第一个
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
