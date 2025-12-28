package com.im.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.im.admin.dto.request.AdminQueryRequest;
import com.im.admin.dto.request.CreateAdminRequest;
import com.im.admin.dto.request.UpdateAdminRequest;
import com.im.admin.dto.response.AdminDetailResponse;

/**
 * 管理员管理服务
 */
public interface AdminManageService {

    /**
     * 分页查询管理员
     */
    IPage<AdminDetailResponse> queryAdmins(AdminQueryRequest request);

    /**
     * 获取管理员详情
     */
    AdminDetailResponse getById(Long id);

    /**
     * 创建管理员
     */
    Long createAdmin(CreateAdminRequest request);

    /**
     * 更新管理员
     */
    void updateAdmin(Long id, UpdateAdminRequest request);

    /**
     * 删除管理员
     */
    void deleteAdmin(Long id, Long operatorId);

    /**
     * 禁用管理员
     */
    void disableAdmin(Long id, Long operatorId);

    /**
     * 启用管理员
     */
    void enableAdmin(Long id);

    /**
     * 统计管理员数量
     */
    long count();
}
