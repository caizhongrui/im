package com.im.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.im.domain.entity.ConversationMember;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 会话成员 Mapper
 */
@Mapper
public interface ConversationMemberMapper extends BaseMapper<ConversationMember> {

    /**
     * 查询用户在会话中的成员信息
     */
    @Select("SELECT * FROM im_conversation_member WHERE conversation_id = #{conversationId} AND user_id = #{userId} AND deleted = 0")
    ConversationMember findByConversationAndUser(@Param("conversationId") Long conversationId, @Param("userId") Long userId);

    /**
     * 查询用户在会话中的成员信息（包括已删除的）
     */
    @Select("SELECT * FROM im_conversation_member WHERE conversation_id = #{conversationId} AND user_id = #{userId}")
    ConversationMember findByConversationAndUserIncludeDeleted(@Param("conversationId") Long conversationId, @Param("userId") Long userId);

    /**
     * 恢复已删除的成员
     */
    @Update("UPDATE im_conversation_member SET deleted = 0, role = #{role}, join_time = #{joinTime}, updated_at = #{updatedAt} WHERE conversation_id = #{conversationId} AND user_id = #{userId}")
    int restoreMember(@Param("conversationId") Long conversationId, @Param("userId") Long userId, @Param("role") String role, @Param("joinTime") LocalDateTime joinTime, @Param("updatedAt") LocalDateTime updatedAt);

    /**
     * 查询会话的所有成员ID
     */
    @Select("SELECT user_id FROM im_conversation_member WHERE conversation_id = #{conversationId} AND deleted = 0")
    List<Long> findMemberIdsByConversation(@Param("conversationId") Long conversationId);

    /**
     * 查询会话的所有成员信息
     */
    @Select("SELECT * FROM im_conversation_member WHERE conversation_id = #{conversationId} AND deleted = 0 ORDER BY role DESC, join_time ASC")
    List<ConversationMember> findMembersByConversation(@Param("conversationId") Long conversationId);

    /**
     * 增加未读数
     */
    @Update("UPDATE im_conversation_member SET unread_count = unread_count + 1 " +
            "WHERE conversation_id = #{conversationId} AND user_id != #{excludeUserId} AND deleted = 0")
    int incrementUnreadCount(@Param("conversationId") Long conversationId, @Param("excludeUserId") Long excludeUserId);

    /**
     * 清空未读数
     */
    @Update("UPDATE im_conversation_member SET unread_count = 0, last_read_message_id = #{messageId} " +
            "WHERE conversation_id = #{conversationId} AND user_id = #{userId}")
    int clearUnreadCount(@Param("conversationId") Long conversationId, @Param("userId") Long userId, @Param("messageId") Long messageId);

    /**
     * 查询用户参与的所有会话ID
     */
    @Select("SELECT conversation_id FROM im_conversation_member WHERE user_id = #{userId} AND deleted = 0")
    List<Long> findConversationIdsByUser(@Param("userId") Long userId);
}
