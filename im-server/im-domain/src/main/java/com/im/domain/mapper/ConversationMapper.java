package com.im.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.im.domain.entity.Conversation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 会话 Mapper
 */
@Mapper
public interface ConversationMapper extends BaseMapper<Conversation> {

    /**
     * 查找私聊会话
     */
    @Select("SELECT c.* FROM im_conversation c " +
            "INNER JOIN im_conversation_member m1 ON c.id = m1.conversation_id AND m1.user_id = #{userId1} AND m1.deleted = 0 " +
            "INNER JOIN im_conversation_member m2 ON c.id = m2.conversation_id AND m2.user_id = #{userId2} AND m2.deleted = 0 " +
            "WHERE c.type = 'PRIVATE' AND c.deleted = 0 " +
            "LIMIT 1")
    Conversation findPrivateConversation(@Param("userId1") Long userId1, @Param("userId2") Long userId2);
}
