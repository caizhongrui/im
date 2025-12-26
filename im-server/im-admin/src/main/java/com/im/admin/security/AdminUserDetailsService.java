package com.im.admin.security;

import com.im.admin.entity.AdminUser;
import com.im.admin.mapper.AdminUserMapper;
import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * 管理员用户认证服务实现
 */
@Service("adminUserDetailsService")
@RequiredArgsConstructor
public class AdminUserDetailsService implements UserDetailsService {

    private final AdminUserMapper adminUserMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AdminUser adminUser = adminUserMapper.findByUsername(username);
        if (adminUser == null) {
            throw new UsernameNotFoundException("管理员不存在: " + username);
        }

        if (AdminUser.STATUS_DISABLED.equals(adminUser.getStatus())) {
            throw new BusinessException(ResultCode.USER_DISABLED, "管理员账户已禁用");
        }

        return AdminUserPrincipal.create(adminUser);
    }
}
