package com.im.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.im.domain.entity.Group;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 群组 Mapper
 */
@Mapper
public interface GroupMapper extends BaseMapper<Group> {

    /**
     * 查询用户加入的群组
     */
    @Select("SELECT g.* FROM im_group g " +
            "INNER JOIN im_conversation_member m ON g.conversation_id = m.conversation_id " +
            "WHERE m.user_id = #{userId} AND m.deleted = 0 AND g.deleted = 0 " +
            "ORDER BY g.created_at DESC")
    List<Group> findUserGroups(@Param("userId") Long userId);

    /**
     * 根据会话ID查询群组
     */
    @Select("SELECT * FROM im_group WHERE conversation_id = #{conversationId} AND deleted = 0")
    Group findByConversationId(@Param("conversationId") Long conversationId);

    /**
     * 根据项目ID查询群组
     */
    @Select("SELECT * FROM im_group WHERE project_id = #{projectId} AND deleted = 0")
    Group findByProjectId(@Param("projectId") Long projectId);
}
