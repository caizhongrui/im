package com.im.openapi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.im.openapi.entity.OAuthAccessToken;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * OAuth 访问令牌 Mapper
 */
@Mapper
public interface OAuthAccessTokenMapper extends BaseMapper<OAuthAccessToken> {

    /**
     * 根据访问令牌查询
     */
    @Select("SELECT * FROM im_oauth_access_token WHERE access_token = #{accessToken} AND revoked = false")
    OAuthAccessToken findByAccessToken(@Param("accessToken") String accessToken);

    /**
     * 根据刷新令牌查询
     */
    @Select("SELECT * FROM im_oauth_access_token WHERE refresh_token = #{refreshToken} AND revoked = false")
    OAuthAccessToken findByRefreshToken(@Param("refreshToken") String refreshToken);

    /**
     * 查询用户对某客户端的有效令牌
     */
    @Select("SELECT * FROM im_oauth_access_token WHERE client_id = #{clientId} AND user_id = #{userId} " +
            "AND revoked = false AND expires_at > NOW() ORDER BY created_at DESC LIMIT 1")
    OAuthAccessToken findValidToken(@Param("clientId") String clientId, @Param("userId") Long userId);

    /**
     * 撤销令牌
     */
    @Update("UPDATE im_oauth_access_token SET revoked = true WHERE access_token = #{accessToken}")
    int revokeByAccessToken(@Param("accessToken") String accessToken);

    /**
     * 撤销用户对某客户端的所有令牌
     */
    @Update("UPDATE im_oauth_access_token SET revoked = true WHERE client_id = #{clientId} AND user_id = #{userId}")
    int revokeByClientAndUser(@Param("clientId") String clientId, @Param("userId") Long userId);

    /**
     * 撤销客户端的所有令牌
     */
    @Update("UPDATE im_oauth_access_token SET revoked = true WHERE client_id = #{clientId}")
    int revokeByClient(@Param("clientId") String clientId);

    /**
     * 删除过期的令牌
     */
    @Delete("DELETE FROM im_oauth_access_token WHERE expires_at < NOW() AND revoked = true")
    int deleteExpiredAndRevoked();

    /**
     * 查询用户授权的所有应用
     */
    @Select("SELECT DISTINCT client_id FROM im_oauth_access_token WHERE user_id = #{userId} AND revoked = false")
    List<String> findAuthorizedClients(@Param("userId") Long userId);
}
