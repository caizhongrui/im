package com.im.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.im.admin.dto.request.CreateUserRequest;
import com.im.admin.dto.request.UserQueryRequest;
import com.im.admin.dto.response.AdminUserResponse;
import com.im.admin.dto.response.PageResponse;
import com.im.admin.service.AdminUserService;
import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import com.im.domain.entity.User;
import com.im.domain.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 管理后台用户服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminUserServiceImpl implements AdminUserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public AdminUserResponse createUser(CreateUserRequest request) {
        // 检查用户名是否已存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, request.getUsername());
        if (userMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ResultCode.USERNAME_EXISTS);
        }

        // 检查邮箱是否已存在
        String email = StringUtils.hasText(request.getEmail()) ? request.getEmail().trim() : null;
        if (email != null) {
            LambdaQueryWrapper<User> emailWrapper = new LambdaQueryWrapper<>();
            emailWrapper.eq(User::getEmail, email);
            if (userMapper.selectCount(emailWrapper) > 0) {
                throw new BusinessException(ResultCode.EMAIL_EXISTS);
            }
        }

        // 检查手机号是否已存在
        String phone = StringUtils.hasText(request.getPhone()) ? request.getPhone().trim() : null;
        if (phone != null) {
            LambdaQueryWrapper<User> phoneWrapper = new LambdaQueryWrapper<>();
            phoneWrapper.eq(User::getPhone, phone);
            if (userMapper.selectCount(phoneWrapper) > 0) {
                throw new BusinessException(ResultCode.PHONE_EXISTS);
            }
        }

        // 创建用户
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(StringUtils.hasText(request.getNickname()) ? request.getNickname() : request.getUsername());
        user.setEmail(email);  // null 不会触发唯一约束
        user.setPhone(phone);  // null 不会触发唯一约束
        user.setStatus(User.STATUS_ACTIVE);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        userMapper.insert(user);

        log.info("创建用户: userId={}, username={}", user.getId(), user.getUsername());

        return toAdminUserResponse(user);
    }

    @Override
    public PageResponse<AdminUserResponse> queryUsers(UserQueryRequest request) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        // 关键词搜索（用户名、昵称、邮箱、手机号）
        if (StringUtils.hasText(request.getKeyword())) {
            String keyword = "%" + request.getKeyword() + "%";
            wrapper.and(w -> w
                    .like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword)
                    .or().like(User::getEmail, keyword)
                    .or().like(User::getPhone, keyword)
            );
        }

        // 状态过滤
        if (StringUtils.hasText(request.getStatus())) {
            wrapper.eq(User::getStatus, request.getStatus());
        }

        // 注册时间范围
        if (request.getStartDate() != null) {
            wrapper.ge(User::getCreatedAt, request.getStartDate().atStartOfDay());
        }
        if (request.getEndDate() != null) {
            wrapper.le(User::getCreatedAt, request.getEndDate().atTime(LocalTime.MAX));
        }

        // 排序
        wrapper.orderByDesc(User::getCreatedAt);

        // 分页查询
        Page<User> page = new Page<>(request.getPage(), request.getSize());
        IPage<User> result = userMapper.selectPage(page, wrapper);

        List<AdminUserResponse> list = result.getRecords().stream()
                .map(this::toAdminUserResponse)
                .collect(Collectors.toList());

        return PageResponse.of(list, result.getTotal(), request.getPage(), request.getSize());
    }

    @Override
    public AdminUserResponse getUserDetail(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        return toAdminUserResponse(user);
    }

    @Override
    @Transactional
    public void disableUser(Long userId, String reason) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        user.setStatus(User.STATUS_DISABLED);
        userMapper.updateById(user);

        log.info("禁用用户: userId={}, reason={}", userId, reason);
    }

    @Override
    @Transactional
    public void enableUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        user.setStatus(User.STATUS_ACTIVE);
        userMapper.updateById(user);

        log.info("启用用户: userId={}", userId);
    }

    @Override
    @Transactional
    public String resetPassword(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        // 生成随机密码
        String newPassword = UUID.randomUUID().toString().substring(0, 8);
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);

        log.info("重置用户密码: userId={}", userId);

        return newPassword;
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        // 逻辑删除
        userMapper.deleteById(userId);

        log.info("删除用户: userId={}", userId);
    }

    @Override
    public long countUsers() {
        return userMapper.selectCount(null);
    }

    @Override
    public long countTodayNewUsers() {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(User::getCreatedAt, todayStart);
        return userMapper.selectCount(wrapper);
    }

    @Override
    public long countActiveUsers(int days) {
        LocalDateTime since = LocalDateTime.now().minusDays(days);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(User::getLastLoginTime, since);
        return userMapper.selectCount(wrapper);
    }

    /**
     * 转换为管理响应
     */
    private AdminUserResponse toAdminUserResponse(User user) {
        return AdminUserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .email(user.getEmail())
                .phone(user.getPhone())
                .status(user.getStatus())
                .statusText(User.STATUS_ACTIVE.equals(user.getStatus()) ? "正常" : "禁用")
                .lastLoginTime(user.getLastLoginTime())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
