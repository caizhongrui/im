package com.im.admin.service.impl;

import com.im.admin.dto.request.AdminLoginRequest;
import com.im.admin.dto.response.AdminLoginResponse;
import com.im.admin.entity.AdminUser;
import com.im.admin.mapper.AdminUserMapper;
import com.im.admin.service.AdminAuthService;
import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import com.im.core.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 管理员认证服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminAuthServiceImpl implements AdminAuthService {

    private final AdminUserMapper adminUserMapper;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    @Override
    public AdminLoginResponse login(AdminLoginRequest request, String ip) {
        // 查找管理员
        AdminUser adminUser = adminUserMapper.findByUsername(request.getUsername());
        if (adminUser == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND, "管理员不存在");
        }

        // 验证密码
        if (!passwordEncoder.matches(request.getPassword(), adminUser.getPassword())) {
            throw new BusinessException(ResultCode.PASSWORD_ERROR, "密码错误");
        }

        // 检查状态
        if (AdminUser.STATUS_DISABLED.equals(adminUser.getStatus())) {
            throw new BusinessException(ResultCode.USER_DISABLED, "管理员账户已禁用");
        }

        // 更新登录信息
        adminUserMapper.updateLoginInfo(adminUser.getId(), LocalDateTime.now(), ip);

        // 生成令牌（使用 admin 类型）
        String accessToken = jwtTokenProvider.generateAccessToken(adminUser.getId(), adminUser.getUsername(), "admin");
        String refreshToken = jwtTokenProvider.generateRefreshToken(adminUser.getId(), "admin");

        log.info("管理员登录成功: {}", adminUser.getUsername());

        return AdminLoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .expiresIn(jwtTokenProvider.getExpiration())
                .admin(AdminLoginResponse.AdminInfo.builder()
                        .id(adminUser.getId())
                        .username(adminUser.getUsername())
                        .nickname(adminUser.getNickname())
                        .avatar(adminUser.getAvatar())
                        .email(adminUser.getEmail())
                        .phone(adminUser.getPhone())
                        .role(adminUser.getRole())
                        .status(adminUser.getStatus())
                        .lastLoginTime(LocalDateTime.now())
                        .createdAt(adminUser.getCreatedAt())
                        .build())
                .build();
    }

    @Override
    public AdminLoginResponse refreshToken(String refreshToken) {
        // 验证刷新令牌
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new BusinessException(ResultCode.TOKEN_INVALID, "刷新令牌无效");
        }

        if (!jwtTokenProvider.isRefreshToken(refreshToken)) {
            throw new BusinessException(ResultCode.TOKEN_INVALID, "不是有效的刷新令牌");
        }

        // 检查是否是管理员令牌
        String userType = jwtTokenProvider.getUserTypeFromToken(refreshToken);
        if (!"admin".equals(userType)) {
            throw new BusinessException(ResultCode.TOKEN_INVALID, "不是管理员令牌");
        }

        // 获取管理员信息
        Long adminId = jwtTokenProvider.getUserIdFromToken(refreshToken);
        AdminUser adminUser = adminUserMapper.selectById(adminId);
        if (adminUser == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND, "管理员不存在");
        }

        if (AdminUser.STATUS_DISABLED.equals(adminUser.getStatus())) {
            throw new BusinessException(ResultCode.USER_DISABLED, "管理员账户已禁用");
        }

        // 生成新令牌
        String newAccessToken = jwtTokenProvider.generateAccessToken(adminUser.getId(), adminUser.getUsername(), "admin");
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(adminUser.getId(), "admin");

        return AdminLoginResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .expiresIn(jwtTokenProvider.getExpiration())
                .admin(AdminLoginResponse.AdminInfo.builder()
                        .id(adminUser.getId())
                        .username(adminUser.getUsername())
                        .nickname(adminUser.getNickname())
                        .avatar(adminUser.getAvatar())
                        .email(adminUser.getEmail())
                        .phone(adminUser.getPhone())
                        .role(adminUser.getRole())
                        .status(adminUser.getStatus())
                        .lastLoginTime(adminUser.getLastLoginTime())
                        .createdAt(adminUser.getCreatedAt())
                        .build())
                .build();
    }
}
