package com.im.core.security;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * 用户认证主体
 * 用于 Spring Security 认证上下文中存储当前登录用户信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPrincipal implements UserDetails {

    private static final String STATUS_ACTIVE = "ACTIVE";

    private Long id;
    private String username;
    private String password;
    private String nickname;
    private String avatar;
    private String status;
    private Collection<? extends GrantedAuthority> authorities;

    /**
     * 从 User 实体创建 UserPrincipal
     */
    public static UserPrincipal create(Long id, String username, String password,
                                        String nickname, String avatar, String status) {
        return create(id, username, password, nickname, avatar, status, "USER");
    }

    /**
     * 从 User 实体创建 UserPrincipal（带角色）
     */
    public static UserPrincipal create(Long id, String username, String password,
                                        String nickname, String avatar, String status, String role) {
        List<GrantedAuthority> authorities = new java.util.ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_USER"));

        // 如果是管理员，添加 ROLE_ADMIN 权限
        if ("ADMIN".equals(role)) {
            authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        }

        return UserPrincipal.builder()
                .id(id)
                .username(username)
                .password(password)
                .nickname(nickname)
                .avatar(avatar)
                .status(status)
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
        return STATUS_ACTIVE.equals(status);
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return STATUS_ACTIVE.equals(status);
    }
}
