package com.im.openapi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.im.openapi.entity.OAuthClient;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * OAuth 客户端 Mapper
 */
@Mapper
public interface OAuthClientMapper extends BaseMapper<OAuthClient> {

    /**
     * 根据 clientId 查询
     */
    @Select("SELECT * FROM im_oauth_client WHERE client_id = #{clientId}")
    OAuthClient findByClientId(@Param("clientId") String clientId);

    /**
     * 查询用户创建的应用
     */
    @Select("SELECT * FROM im_oauth_client WHERE owner_id = #{ownerId} ORDER BY created_at DESC")
    List<OAuthClient> findByOwnerId(@Param("ownerId") Long ownerId);

    /**
     * 根据状态查询
     */
    @Select("SELECT * FROM im_oauth_client WHERE status = #{status} ORDER BY created_at DESC")
    List<OAuthClient> findByStatus(@Param("status") String status);

    /**
     * 验证 client_id 和 client_secret
     */
    @Select("SELECT * FROM im_oauth_client WHERE client_id = #{clientId} AND client_secret = #{clientSecret}")
    OAuthClient findByClientIdAndSecret(@Param("clientId") String clientId, @Param("clientSecret") String clientSecret);
}
