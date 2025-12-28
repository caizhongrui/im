package com.im.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.im.admin.annotation.AuditAction;
import com.im.admin.dto.request.AdminQueryRequest;
import com.im.admin.dto.request.CreateAdminRequest;
import com.im.admin.dto.request.UpdateAdminRequest;
import com.im.admin.dto.response.AdminDetailResponse;
import com.im.admin.dto.response.PageResponse;
import com.im.admin.entity.AuditLog;
import com.im.admin.security.AdminUserPrincipal;
import com.im.admin.service.AdminManageService;
import com.im.common.result.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员管理控制器
 */
@RestController
@RequestMapping("/admin/admins")
@RequiredArgsConstructor
public class AdminManageController {

    private final AdminManageService adminManageService;

    /**
     * 分页查询管理员
     */
    @GetMapping
    public Result<PageResponse<AdminDetailResponse>> queryAdmins(AdminQueryRequest request) {
        IPage<AdminDetailResponse> page = adminManageService.queryAdmins(request);
        return Result.success(PageResponse.of(page));
    }

    /**
     * 获取管理员详情
     */
    @GetMapping("/{id}")
    public Result<AdminDetailResponse> getDetail(@PathVariable Long id) {
        AdminDetailResponse detail = adminManageService.getById(id);
        return Result.success(detail);
    }

    /**
     * 创建管理员
     */
    @PostMapping
    @AuditAction(action = AuditLog.ACTION_CREATE, module = AuditLog.MODULE_ADMIN,
            targetType = "admin", description = "创建管理员")
    public Result<Long> createAdmin(@Valid @RequestBody CreateAdminRequest request) {
        Long id = adminManageService.createAdmin(request);
        return Result.success(id);
    }

    /**
     * 更新管理员
     */
    @PutMapping("/{id}")
    @AuditAction(action = AuditLog.ACTION_UPDATE, module = AuditLog.MODULE_ADMIN,
            targetType = "admin", description = "更新管理员")
    public Result<Void> updateAdmin(@PathVariable Long id, @RequestBody UpdateAdminRequest request) {
        adminManageService.updateAdmin(id, request);
        return Result.success();
    }

    /**
     * 删除管理员
     */
    @DeleteMapping("/{id}")
    @AuditAction(action = AuditLog.ACTION_DELETE, module = AuditLog.MODULE_ADMIN,
            targetType = "admin", description = "删除管理员")
    public Result<Void> deleteAdmin(
            @PathVariable Long id,
            @AuthenticationPrincipal AdminUserPrincipal principal) {
        adminManageService.deleteAdmin(id, principal.getId());
        return Result.success();
    }

    /**
     * 禁用管理员
     */
    @PostMapping("/{id}/disable")
    @AuditAction(action = AuditLog.ACTION_DISABLE, module = AuditLog.MODULE_ADMIN,
            targetType = "admin", description = "禁用管理员")
    public Result<Void> disableAdmin(
            @PathVariable Long id,
            @AuthenticationPrincipal AdminUserPrincipal principal) {
        adminManageService.disableAdmin(id, principal.getId());
        return Result.success();
    }

    /**
     * 启用管理员
     */
    @PostMapping("/{id}/enable")
    @AuditAction(action = AuditLog.ACTION_ENABLE, module = AuditLog.MODULE_ADMIN,
            targetType = "admin", description = "启用管理员")
    public Result<Void> enableAdmin(@PathVariable Long id) {
        adminManageService.enableAdmin(id);
        return Result.success();
    }
}
