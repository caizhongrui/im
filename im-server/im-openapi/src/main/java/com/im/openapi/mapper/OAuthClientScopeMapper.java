package com.im.openapi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.im.openapi.entity.OAuthClientScope;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * OAuth 客户端权限范围 Mapper
 */
@Mapper
public interface OAuthClientScopeMapper extends BaseMapper<OAuthClientScope> {

    /**
     * 查询客户端的权限范围
     */
    @Select("SELECT * FROM im_oauth_client_scope WHERE client_id = #{clientId}")
    List<OAuthClientScope> findByClientId(@Param("clientId") String clientId);

    /**
     * 查询客户端的权限范围列表（仅返回 scope 字段）
     */
    @Select("SELECT scope FROM im_oauth_client_scope WHERE client_id = #{clientId}")
    List<String> findScopesByClientId(@Param("clientId") String clientId);

    /**
     * 删除客户端的所有权限
     */
    @Delete("DELETE FROM im_oauth_client_scope WHERE client_id = #{clientId}")
    int deleteByClientId(@Param("clientId") String clientId);

    /**
     * 检查客户端是否有某个权限
     */
    @Select("SELECT COUNT(*) > 0 FROM im_oauth_client_scope WHERE client_id = #{clientId} AND scope = #{scope}")
    boolean hasScope(@Param("clientId") String clientId, @Param("scope") String scope);
}
