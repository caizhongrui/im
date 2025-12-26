package com.im.openapi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.im.openapi.entity.OAuthAuthorizationCode;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * OAuth 授权码 Mapper
 */
@Mapper
public interface OAuthAuthorizationCodeMapper extends BaseMapper<OAuthAuthorizationCode> {

    /**
     * 根据授权码查询
     */
    @Select("SELECT * FROM im_oauth_authorization_code WHERE code = #{code}")
    OAuthAuthorizationCode findByCode(@Param("code") String code);

    /**
     * 标记授权码已使用
     */
    @Update("UPDATE im_oauth_authorization_code SET used = true WHERE code = #{code}")
    int markAsUsed(@Param("code") String code);

    /**
     * 删除过期的授权码
     */
    @Delete("DELETE FROM im_oauth_authorization_code WHERE expires_at < NOW()")
    int deleteExpired();

    /**
     * 删除用户对某客户端的授权码
     */
    @Delete("DELETE FROM im_oauth_authorization_code WHERE client_id = #{clientId} AND user_id = #{userId}")
    int deleteByClientAndUser(@Param("clientId") String clientId, @Param("userId") Long userId);
}
