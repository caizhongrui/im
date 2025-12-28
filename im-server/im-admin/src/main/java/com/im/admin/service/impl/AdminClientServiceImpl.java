package com.im.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.im.admin.dto.request.ClientQueryRequest;
import com.im.admin.dto.response.AdminClientResponse;
import com.im.admin.dto.response.PageResponse;
import com.im.admin.service.AdminClientService;
import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import com.im.domain.entity.User;
import com.im.domain.mapper.UserMapper;
import com.im.openapi.entity.ApiCallLog;
import com.im.openapi.entity.OAuthClient;
import com.im.openapi.entity.OAuthClientScope;
import com.im.openapi.mapper.ApiCallLogMapper;
import com.im.openapi.mapper.OAuthClientMapper;
import com.im.openapi.mapper.OAuthClientScopeMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 管理后台接入方服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminClientServiceImpl implements AdminClientService {

    private final OAuthClientMapper oAuthClientMapper;
    private final OAuthClientScopeMapper oAuthClientScopeMapper;
    private final ApiCallLogMapper apiCallLogMapper;
    private final UserMapper userMapper;

    @Override
    public PageResponse<AdminClientResponse> queryClients(ClientQueryRequest request) {
        LambdaQueryWrapper<OAuthClient> wrapper = new LambdaQueryWrapper<>();

        // 关键词搜索
        if (StringUtils.hasText(request.getKeyword())) {
            String keyword = "%" + request.getKeyword() + "%";
            wrapper.and(w -> w
                    .like(OAuthClient::getName, keyword)
                    .or().like(OAuthClient::getClientId, keyword)
            );
        }

        // 状态过滤
        if (request.getStatus() != null) {
            wrapper.eq(OAuthClient::getStatus, request.getStatus());
        }

        // 时间范围
        if (request.getStartDate() != null) {
            wrapper.ge(OAuthClient::getCreatedAt, request.getStartDate().atStartOfDay());
        }
        if (request.getEndDate() != null) {
            wrapper.le(OAuthClient::getCreatedAt, request.getEndDate().atTime(LocalTime.MAX));
        }

        // 排序
        wrapper.orderByDesc(OAuthClient::getCreatedAt);

        // 分页查询
        Page<OAuthClient> page = new Page<>(request.getPage(), request.getSize());
        IPage<OAuthClient> result = oAuthClientMapper.selectPage(page, wrapper);

        List<AdminClientResponse> list = result.getRecords().stream()
                .map(this::toAdminClientResponse)
                .collect(Collectors.toList());

        return PageResponse.of(list, result.getTotal(), request.getPage(), request.getSize());
    }

    @Override
    public AdminClientResponse getClientDetail(Long id) {
        OAuthClient client = oAuthClientMapper.selectById(id);
        if (client == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "接入方不存在");
        }
        return toAdminClientResponse(client);
    }

    @Override
    @Transactional
    public void approveClient(Long id) {
        OAuthClient client = oAuthClientMapper.selectById(id);
        if (client == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "接入方不存在");
        }

        client.setStatus(OAuthClient.STATUS_APPROVED);
        oAuthClientMapper.updateById(client);

        log.info("审核通过接入方: id={}", id);
    }

    @Override
    @Transactional
    public void rejectClient(Long id, String reason) {
        OAuthClient client = oAuthClientMapper.selectById(id);
        if (client == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "接入方不存在");
        }

        // 删除接入方
        oAuthClientMapper.deleteById(id);

        // 删除权限
        LambdaQueryWrapper<OAuthClientScope> scopeWrapper = new LambdaQueryWrapper<>();
        scopeWrapper.eq(OAuthClientScope::getClientId, client.getClientId());
        oAuthClientScopeMapper.delete(scopeWrapper);

        log.info("拒绝接入方申请: id={}, reason={}", id, reason);
    }

    @Override
    @Transactional
    public void disableClient(Long id, String reason) {
        OAuthClient client = oAuthClientMapper.selectById(id);
        if (client == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "接入方不存在");
        }

        client.setStatus(OAuthClient.STATUS_DISABLED);
        oAuthClientMapper.updateById(client);

        log.info("禁用接入方: id={}, reason={}", id, reason);
    }

    @Override
    @Transactional
    public void enableClient(Long id) {
        OAuthClient client = oAuthClientMapper.selectById(id);
        if (client == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "接入方不存在");
        }

        client.setStatus(OAuthClient.STATUS_APPROVED);
        oAuthClientMapper.updateById(client);

        log.info("启用接入方: id={}", id);
    }

    @Override
    @Transactional
    public String resetClientSecret(Long id) {
        OAuthClient client = oAuthClientMapper.selectById(id);
        if (client == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "接入方不存在");
        }

        String newSecret = UUID.randomUUID().toString().replace("-", "");
        client.setClientSecret(newSecret);
        oAuthClientMapper.updateById(client);

        log.info("重置接入方密钥: id={}", id);

        return newSecret;
    }

    @Override
    @Transactional
    public void deleteClient(Long id) {
        OAuthClient client = oAuthClientMapper.selectById(id);
        if (client == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "接入方不存在");
        }

        // 删除接入方
        oAuthClientMapper.deleteById(id);

        // 删除权限
        LambdaQueryWrapper<OAuthClientScope> scopeWrapper = new LambdaQueryWrapper<>();
        scopeWrapper.eq(OAuthClientScope::getClientId, client.getClientId());
        oAuthClientScopeMapper.delete(scopeWrapper);

        log.info("删除接入方: id={}", id);
    }

    @Override
    @Transactional
    public void updateScopes(Long id, List<String> scopes) {
        OAuthClient client = oAuthClientMapper.selectById(id);
        if (client == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "接入方不存在");
        }

        // 删除旧权限
        LambdaQueryWrapper<OAuthClientScope> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(OAuthClientScope::getClientId, client.getClientId());
        oAuthClientScopeMapper.delete(deleteWrapper);

        // 添加新权限
        for (String scope : scopes) {
            OAuthClientScope clientScope = new OAuthClientScope();
            clientScope.setClientId(client.getClientId());
            clientScope.setScope(scope);
            oAuthClientScopeMapper.insert(clientScope);
        }

        log.info("更新接入方权限: id={}, scopes={}", id, scopes);
    }

    @Override
    public Map<String, Long> getClientStats() {
        Map<String, Long> stats = new HashMap<>();

        // 总数
        stats.put("total", oAuthClientMapper.selectCount(null));

        // 待审核
        LambdaQueryWrapper<OAuthClient> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(OAuthClient::getStatus, 0);
        stats.put("pending", oAuthClientMapper.selectCount(pendingWrapper));

        // 正常
        LambdaQueryWrapper<OAuthClient> activeWrapper = new LambdaQueryWrapper<>();
        activeWrapper.eq(OAuthClient::getStatus, 1);
        stats.put("active", oAuthClientMapper.selectCount(activeWrapper));

        // 禁用
        LambdaQueryWrapper<OAuthClient> disabledWrapper = new LambdaQueryWrapper<>();
        disabledWrapper.eq(OAuthClient::getStatus, 2);
        stats.put("disabled", oAuthClientMapper.selectCount(disabledWrapper));

        return stats;
    }

    /**
     * 转换为管理响应
     */
    private AdminClientResponse toAdminClientResponse(OAuthClient client) {
        // 获取所有者信息
        User owner = userMapper.selectById(client.getOwnerId());

        // 获取权限范围
        LambdaQueryWrapper<OAuthClientScope> scopeWrapper = new LambdaQueryWrapper<>();
        scopeWrapper.eq(OAuthClientScope::getClientId, client.getClientId());
        List<OAuthClientScope> scopeList = oAuthClientScopeMapper.selectList(scopeWrapper);
        List<String> scopes = scopeList.stream()
                .map(OAuthClientScope::getScope)
                .collect(Collectors.toList());

        // 获取API调用统计
        LambdaQueryWrapper<ApiCallLog> callWrapper = new LambdaQueryWrapper<>();
        callWrapper.eq(ApiCallLog::getClientId, client.getClientId());
        long apiCallCount = apiCallLogMapper.selectCount(callWrapper);

        // 今日调用数
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LambdaQueryWrapper<ApiCallLog> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.eq(ApiCallLog::getClientId, client.getClientId())
                   .ge(ApiCallLog::getCreatedAt, todayStart);
        long todayCallCount = apiCallLogMapper.selectCount(todayWrapper);

        // 回调URL
        List<String> callbackUrls = client.getCallbackUrls() != null ? client.getCallbackUrls() : new ArrayList<>();

        // 状态文本
        String statusText;
        String status = client.getStatus();
        if (OAuthClient.STATUS_PENDING.equals(status)) {
            statusText = "待审核";
        } else if (OAuthClient.STATUS_APPROVED.equals(status)) {
            statusText = "正常";
        } else if (OAuthClient.STATUS_DISABLED.equals(status)) {
            statusText = "禁用";
        } else if (OAuthClient.STATUS_REJECTED.equals(status)) {
            statusText = "已拒绝";
        } else {
            statusText = "未知";
        }

        return AdminClientResponse.builder()
                .id(client.getId())
                .clientId(client.getClientId())
                .name(client.getName())
                .description(client.getDescription())
                .logo(client.getLogo())
                .homepageUrl(client.getHomepageUrl())
                .callbackUrls(callbackUrls)
                .ownerId(client.getOwnerId())
                .ownerName(owner != null ? owner.getNickname() : null)
                .status(client.getStatus())
                .statusText(statusText)
                .scopes(scopes)
                .apiCallCount(apiCallCount)
                .todayCallCount(todayCallCount)
                .createdAt(client.getCreatedAt())
                .build();
    }
}
