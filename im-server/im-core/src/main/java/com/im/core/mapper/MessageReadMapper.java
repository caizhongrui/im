package com.im.core.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.im.core.entity.MessageRead;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 消息已读状态Mapper
 */
@Mapper
public interface MessageReadMapper extends BaseMapper<MessageRead> {

    /**
     * 查询消息的已读用户ID列表
     */
    @Select("SELECT user_id FROM im_message_read WHERE message_id = #{messageId}")
    List<Long> findReadUserIds(@Param("messageId") Long messageId);

    /**
     * 统计消息已读人数
     */
    @Select("SELECT COUNT(*) FROM im_message_read WHERE message_id = #{messageId}")
    int countReadUsers(@Param("messageId") Long messageId);

    /**
     * 检查用户是否已读消息
     */
    @Select("SELECT COUNT(*) > 0 FROM im_message_read WHERE message_id = #{messageId} AND user_id = #{userId}")
    boolean isRead(@Param("messageId") Long messageId, @Param("userId") Long userId);

    /**
     * 查询用户已读的消息ID列表
     */
    @Select("SELECT message_id FROM im_message_read WHERE user_id = #{userId} AND message_id IN (${messageIds})")
    List<Long> findUserReadMessageIds(@Param("userId") Long userId, @Param("messageIds") String messageIds);

    /**
     * 批量查询消息的已读人数
     */
    @Select("<script>" +
            "SELECT message_id, COUNT(*) as count FROM im_message_read " +
            "WHERE message_id IN " +
            "<foreach collection='messageIds' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            " GROUP BY message_id" +
            "</script>")
    List<MessageReadCount> countReadUsersByMessageIds(@Param("messageIds") List<Long> messageIds);

    /**
     * 已读人数统计结果
     */
    interface MessageReadCount {
        Long getMessageId();
        Integer getCount();
    }
}
