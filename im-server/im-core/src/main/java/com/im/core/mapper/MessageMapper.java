package com.im.core.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.im.core.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 消息 Mapper
 */
@Mapper
public interface MessageMapper extends BaseMapper<Message> {

    /**
     * 查询会话中用户未读的消息
     */
    @Select("SELECT * FROM im_message WHERE conversation_id = #{conversationId} " +
            "AND id > #{lastReadMessageId} AND deleted = 0 " +
            "ORDER BY id ASC")
    List<Message> findUnreadMessages(@Param("conversationId") Long conversationId,
                                     @Param("userId") Long userId,
                                     @Param("lastReadMessageId") Long lastReadMessageId);

    /**
     * 查询会话的消息列表（分页）
     */
    @Select("SELECT * FROM im_message WHERE conversation_id = #{conversationId} " +
            "AND deleted = 0 ORDER BY send_time DESC LIMIT #{limit} OFFSET #{offset}")
    List<Message> findByConversation(@Param("conversationId") Long conversationId,
                                     @Param("offset") int offset,
                                     @Param("limit") int limit);

    /**
     * 查询会话中某个消息之前的消息（用于历史消息加载）
     */
    @Select("SELECT * FROM im_message WHERE conversation_id = #{conversationId} " +
            "AND id < #{beforeMessageId} AND deleted = 0 " +
            "ORDER BY send_time DESC LIMIT #{limit}")
    List<Message> findBeforeMessage(@Param("conversationId") Long conversationId,
                                    @Param("beforeMessageId") Long beforeMessageId,
                                    @Param("limit") int limit);

    /**
     * 统计会话中某消息之后的未读消息数
     */
    @Select("SELECT COUNT(*) FROM im_message WHERE conversation_id = #{conversationId} " +
            "AND id > #{lastReadMessageId} AND sender_id != #{userId} AND deleted = 0")
    int countUnreadMessages(@Param("conversationId") Long conversationId,
                            @Param("userId") Long userId,
                            @Param("lastReadMessageId") Long lastReadMessageId);
}
