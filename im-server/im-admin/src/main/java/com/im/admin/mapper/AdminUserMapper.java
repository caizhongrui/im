package com.im.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.im.admin.entity.AdminUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 管理员用户 Mapper
 */
@Mapper
public interface AdminUserMapper extends BaseMapper<AdminUser> {

    /**
     * 根据用户名查询
     */
    @Select("SELECT * FROM im_admin_user WHERE username = #{username}")
    AdminUser findByUsername(@Param("username") String username);

    /**
     * 更新最后登录信息
     */
    @Update("UPDATE im_admin_user SET last_login_time = #{loginTime}, last_login_ip = #{loginIp} WHERE id = #{id}")
    int updateLoginInfo(@Param("id") Long id, @Param("loginTime") java.time.LocalDateTime loginTime, @Param("loginIp") String loginIp);
}
