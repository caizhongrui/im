package com.im.openapi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import com.im.core.entity.User;
import com.im.core.mapper.UserMapper;
import com.im.openapi.dto.request.OpenCreateUserRequest;
import com.im.openapi.dto.response.OpenUserResponse;
import com.im.openapi.service.OpenUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 开放平台 - 用户服务实现
 * 逻辑与管理端 AdminUserService 保持一致
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OpenUserServiceImpl implements OpenUserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public OpenUserResponse createUser(OpenCreateUserRequest request) {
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
        user.setAvatar(request.getAvatar());
        user.setEmail(email);
        user.setPhone(phone);
        user.setStatus(User.STATUS_ACTIVE);
        user.setRole(User.ROLE_USER);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        userMapper.insert(user);

        log.info("开放API创建用户: userId={}, username={}", user.getId(), user.getUsername());

        return OpenUserResponse.fromEntity(user);
    }

    @Override
    public OpenUserResponse getUserById(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        return OpenUserResponse.fromEntity(user);
    }

    @Override
    public OpenUserResponse getUserByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User user = userMapper.selectOne(wrapper);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        return OpenUserResponse.fromEntity(user);
    }

    @Override
    public List<OpenUserResponse> searchUsers(String keyword, int page, int size) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(keyword)) {
            String like = "%" + keyword + "%";
            wrapper.and(w -> w
                    .like(User::getUsername, like)
                    .or().like(User::getNickname, like)
                    .or().like(User::getEmail, like)
                    .or().like(User::getPhone, like)
            );
        }

        wrapper.orderByDesc(User::getCreatedAt);

        Page<User> pageObj = new Page<>(page, size);
        IPage<User> result = userMapper.selectPage(pageObj, wrapper);

        return result.getRecords().stream()
                .map(OpenUserResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public OpenUserResponse updateUser(Long userId, String nickname, String avatar, String email, String phone) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        if (StringUtils.hasText(nickname)) {
            user.setNickname(nickname);
        }
        if (avatar != null) {
            user.setAvatar(avatar);
        }
        if (email != null) {
            // 检查邮箱唯一性
            if (StringUtils.hasText(email) && !email.equals(user.getEmail())) {
                LambdaQueryWrapper<User> emailWrapper = new LambdaQueryWrapper<>();
                emailWrapper.eq(User::getEmail, email).ne(User::getId, userId);
                if (userMapper.selectCount(emailWrapper) > 0) {
                    throw new BusinessException(ResultCode.EMAIL_EXISTS);
                }
            }
            user.setEmail(StringUtils.hasText(email) ? email : null);
        }
        if (phone != null) {
            // 检查手机号唯一性
            if (StringUtils.hasText(phone) && !phone.equals(user.getPhone())) {
                LambdaQueryWrapper<User> phoneWrapper = new LambdaQueryWrapper<>();
                phoneWrapper.eq(User::getPhone, phone).ne(User::getId, userId);
                if (userMapper.selectCount(phoneWrapper) > 0) {
                    throw new BusinessException(ResultCode.PHONE_EXISTS);
                }
            }
            user.setPhone(StringUtils.hasText(phone) ? phone : null);
        }

        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);

        log.info("开放API更新用户: userId={}", userId);

        return OpenUserResponse.fromEntity(user);
    }

    @Override
    @Transactional
    public void disableUser(Long userId, String reason) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        user.setStatus(User.STATUS_DISABLED);
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);

        log.info("开放API禁用用户: userId={}, reason={}", userId, reason);
    }

    @Override
    @Transactional
    public void enableUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        user.setStatus(User.STATUS_ACTIVE);
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);

        log.info("开放API启用用户: userId={}", userId);
    }

    @Override
    @Transactional
    public String resetPassword(Long userId, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);

        log.info("开放API重置用户密码: userId={}", userId);

        return newPassword;
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        userMapper.deleteById(userId);

        log.info("开放API删除用户: userId={}", userId);
    }
}
