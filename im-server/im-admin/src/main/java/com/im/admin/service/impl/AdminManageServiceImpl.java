package com.im.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.im.admin.dto.request.AdminQueryRequest;
import com.im.admin.dto.request.CreateAdminRequest;
import com.im.admin.dto.request.UpdateAdminRequest;
import com.im.admin.dto.response.AdminDetailResponse;
import com.im.admin.entity.AdminUser;
import com.im.admin.mapper.AdminUserMapper;
import com.im.admin.service.AdminManageService;
import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 管理员管理服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminManageServiceImpl implements AdminManageService {

    private final AdminUserMapper adminUserMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public IPage<AdminDetailResponse> queryAdmins(AdminQueryRequest request) {
        Page<AdminUser> page = new Page<>(request.getPage(), request.getSize());

        LambdaQueryWrapper<AdminUser> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(request.getUsername())) {
            wrapper.like(AdminUser::getUsername, request.getUsername());
        }
        if (StringUtils.hasText(request.getRole())) {
            wrapper.eq(AdminUser::getRole, request.getRole());
        }
        if (StringUtils.hasText(request.getStatus())) {
            wrapper.eq(AdminUser::getStatus, request.getStatus());
        }

        wrapper.orderByDesc(AdminUser::getCreatedAt);

        IPage<AdminUser> adminPage = adminUserMapper.selectPage(page, wrapper);

        return adminPage.convert(this::toDetailResponse);
    }

    @Override
    public AdminDetailResponse getById(Long id) {
        AdminUser admin = adminUserMapper.selectById(id);
        if (admin == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "管理员不存在");
        }
        return toDetailResponse(admin);
    }

    @Override
    public Long createAdmin(CreateAdminRequest request) {
        // 检查用户名是否已存在
        AdminUser existing = adminUserMapper.findByUsername(request.getUsername());
        if (existing != null) {
            throw new BusinessException(ResultCode.FAIL, "用户名已存在");
        }

        AdminUser admin = new AdminUser();
        admin.setUsername(request.getUsername());
        admin.setPassword(passwordEncoder.encode(request.getPassword()));
        admin.setNickname(request.getNickname() != null ? request.getNickname() : request.getUsername());
        admin.setEmail(request.getEmail());
        admin.setPhone(request.getPhone());
        admin.setRole(request.getRole() != null ? request.getRole() : AdminUser.ROLE_ADMIN);
        admin.setStatus(AdminUser.STATUS_ACTIVE);
        admin.setCreatedAt(LocalDateTime.now());
        admin.setUpdatedAt(LocalDateTime.now());

        adminUserMapper.insert(admin);
        log.info("创建管理员: id={}, username={}", admin.getId(), admin.getUsername());

        return admin.getId();
    }

    @Override
    public void updateAdmin(Long id, UpdateAdminRequest request) {
        AdminUser admin = adminUserMapper.selectById(id);
        if (admin == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "管理员不存在");
        }

        if (StringUtils.hasText(request.getNickname())) {
            admin.setNickname(request.getNickname());
        }
        if (StringUtils.hasText(request.getEmail())) {
            admin.setEmail(request.getEmail());
        }
        if (StringUtils.hasText(request.getPhone())) {
            admin.setPhone(request.getPhone());
        }
        if (StringUtils.hasText(request.getRole())) {
            // 超级管理员角色不能被修改
            if (AdminUser.ROLE_SUPER_ADMIN.equals(admin.getRole()) &&
                    !AdminUser.ROLE_SUPER_ADMIN.equals(request.getRole())) {
                throw new BusinessException(ResultCode.FORBIDDEN, "不能修改超级管理员角色");
            }
            admin.setRole(request.getRole());
        }
        if (StringUtils.hasText(request.getPassword())) {
            admin.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        admin.setUpdatedAt(LocalDateTime.now());
        adminUserMapper.updateById(admin);
        log.info("更新管理员: id={}", id);
    }

    @Override
    public void deleteAdmin(Long id, Long operatorId) {
        AdminUser admin = adminUserMapper.selectById(id);
        if (admin == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "管理员不存在");
        }

        // 不能删除自己
        if (id.equals(operatorId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "不能删除自己");
        }

        // 不能删除超级管理员
        if (AdminUser.ROLE_SUPER_ADMIN.equals(admin.getRole())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "不能删除超级管理员");
        }

        adminUserMapper.deleteById(id);
        log.info("删除管理员: id={}", id);
    }

    @Override
    public void disableAdmin(Long id, Long operatorId) {
        AdminUser admin = adminUserMapper.selectById(id);
        if (admin == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "管理员不存在");
        }

        // 不能禁用自己
        if (id.equals(operatorId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "不能禁用自己");
        }

        // 不能禁用超级管理员
        if (AdminUser.ROLE_SUPER_ADMIN.equals(admin.getRole())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "不能禁用超级管理员");
        }

        admin.setStatus(AdminUser.STATUS_DISABLED);
        admin.setUpdatedAt(LocalDateTime.now());
        adminUserMapper.updateById(admin);
        log.info("禁用管理员: id={}", id);
    }

    @Override
    public void enableAdmin(Long id) {
        AdminUser admin = adminUserMapper.selectById(id);
        if (admin == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "管理员不存在");
        }

        admin.setStatus(AdminUser.STATUS_ACTIVE);
        admin.setUpdatedAt(LocalDateTime.now());
        adminUserMapper.updateById(admin);
        log.info("启用管理员: id={}", id);
    }

    @Override
    public long count() {
        return adminUserMapper.selectCount(null);
    }

    private AdminDetailResponse toDetailResponse(AdminUser admin) {
        return AdminDetailResponse.builder()
                .id(admin.getId())
                .username(admin.getUsername())
                .nickname(admin.getNickname())
                .avatar(admin.getAvatar())
                .email(admin.getEmail())
                .phone(admin.getPhone())
                .role(admin.getRole())
                .status(admin.getStatus())
                .lastLoginTime(admin.getLastLoginTime())
                .lastLoginIp(admin.getLastLoginIp())
                .createdAt(admin.getCreatedAt())
                .build();
    }
}
