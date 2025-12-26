package com.im.admin.security;

import com.im.admin.entity.AdminUser;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * 管理员用户认证主体
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminUserPrincipal implements UserDetails {

    private Long id;
    private String username;
    private String password;
    private String nickname;
    private String avatar;
    private String role;
    private String status;
    private Collection<? extends GrantedAuthority> authorities;

    /**
     * 从 AdminUser 实体创建 AdminUserPrincipal
     */
    public static AdminUserPrincipal create(AdminUser adminUser) {
        List<GrantedAuthority> authorities = new ArrayList<>();

        // 添加 ROLE_ADMIN 权限
        authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));

        // 如果是超级管理员，添加 ROLE_SUPER_ADMIN 权限
        if (AdminUser.ROLE_SUPER_ADMIN.equals(adminUser.getRole())) {
            authorities.add(new SimpleGrantedAuthority("ROLE_SUPER_ADMIN"));
        }

        return AdminUserPrincipal.builder()
                .id(adminUser.getId())
                .username(adminUser.getUsername())
                .password(adminUser.getPassword())
                .nickname(adminUser.getNickname())
                .avatar(adminUser.getAvatar())
                .role(adminUser.getRole())
                .status(adminUser.getStatus())
                .authorities(authorities)
                .build();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return AdminUser.STATUS_ACTIVE.equals(status);
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return AdminUser.STATUS_ACTIVE.equals(status);
    }
}
