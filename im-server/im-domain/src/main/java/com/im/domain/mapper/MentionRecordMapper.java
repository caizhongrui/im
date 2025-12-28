package com.im.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.im.domain.entity.MentionRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * @提醒记录 Mapper
 */
@Mapper
public interface MentionRecordMapper extends BaseMapper<MentionRecord> {

    /**
     * 查询用户被@的消息ID列表
     */
    @Select("SELECT message_id FROM im_mention_record WHERE mentioned_user_id = #{userId} AND deleted = 0 " +
            "ORDER BY id DESC")
    List<Long> findMentionedMessageIds(@Param("userId") Long userId);

    /**
     * 查询用户被@的消息ID列表（分页）
     */
    @Select("<script>" +
            "SELECT message_id FROM im_mention_record WHERE mentioned_user_id = #{userId} AND deleted = 0 " +
            "<if test='beforeId != null'> AND message_id &lt; #{beforeId} </if>" +
            "ORDER BY message_id DESC LIMIT #{limit}" +
            "</script>")
    List<Long> findMentionedMessageIdsPaged(@Param("userId") Long userId,
                                             @Param("beforeId") Long beforeId,
                                             @Param("limit") int limit);

    /**
     * 获取未读@消息数
     */
    @Select("SELECT COUNT(*) FROM im_mention_record WHERE mentioned_user_id = #{userId} AND is_read = 0 AND deleted = 0")
    int countUnreadMentions(@Param("userId") Long userId);

    /**
     * 标记@消息已读
     */
    @Update("UPDATE im_mention_record SET is_read = 1, read_time = NOW() " +
            "WHERE mentioned_user_id = #{userId} AND message_id = #{messageId}")
    int markAsRead(@Param("userId") Long userId, @Param("messageId") Long messageId);

    /**
     * 标记所有@消息已读
     */
    @Update("UPDATE im_mention_record SET is_read = 1, read_time = NOW() " +
            "WHERE mentioned_user_id = #{userId} AND is_read = 0")
    int markAllAsRead(@Param("userId") Long userId);
}
