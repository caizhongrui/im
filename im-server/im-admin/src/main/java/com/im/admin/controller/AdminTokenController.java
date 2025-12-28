package com.im.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.im.admin.annotation.AuditAction;
import com.im.admin.dto.request.TokenQueryRequest;
import com.im.admin.dto.response.PageResponse;
import com.im.admin.dto.response.TokenResponse;
import com.im.admin.entity.AuditLog;
import com.im.admin.service.AdminTokenService;
import com.im.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * Token 管理控制器
 */
@RestController
@RequestMapping("/admin/oauth/tokens")
@RequiredArgsConstructor
public class AdminTokenController {

    private final AdminTokenService adminTokenService;

    /**
     * 分页查询 Token
     */
    @GetMapping
    public Result<PageResponse<TokenResponse>> queryTokens(TokenQueryRequest request) {
        IPage<TokenResponse> page = adminTokenService.queryTokens(request);
        return Result.success(PageResponse.of(page));
    }

    /**
     * 撤销 Token
     */
    @DeleteMapping("/{tokenId}")
    @AuditAction(action = AuditLog.ACTION_DELETE, module = AuditLog.MODULE_CLIENT,
            targetType = "token", description = "撤销 Token")
    public Result<Void> revokeToken(@PathVariable Long tokenId) {
        adminTokenService.revokeToken(tokenId);
        return Result.success();
    }

    /**
     * 撤销客户端的所有 Token
     */
    @DeleteMapping("/client/{clientId}")
    @AuditAction(action = AuditLog.ACTION_DELETE, module = AuditLog.MODULE_CLIENT,
            targetType = "token", description = "撤销客户端所有 Token")
    public Result<Void> revokeByClient(@PathVariable String clientId) {
        adminTokenService.revokeByClient(clientId);
        return Result.success();
    }

    /**
     * 统计有效 Token 数量
     */
    @GetMapping("/count")
    public Result<Long> countValidTokens() {
        return Result.success(adminTokenService.countValidTokens());
    }

    /**
     * 清理过期的 Token
     */
    @PostMapping("/cleanup")
    @AuditAction(action = AuditLog.ACTION_DELETE, module = AuditLog.MODULE_CLIENT,
            targetType = "token", description = "清理过期 Token")
    public Result<Integer> cleanupExpiredTokens() {
        return Result.success(adminTokenService.cleanupExpiredTokens());
    }
}
