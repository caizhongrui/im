package com.im.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.im.domain.entity.QuickReply;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 快捷回复Mapper
 */
@Mapper
public interface QuickReplyMapper extends BaseMapper<QuickReply> {

    /**
     * 查询用户的快捷回复列表
     */
    @Select("SELECT * FROM im_quick_reply WHERE user_id = #{userId} ORDER BY sort_order, id")
    List<QuickReply> findByUserId(@Param("userId") Long userId);

    /**
     * 查询用户的快捷回复数量
     */
    @Select("SELECT COUNT(*) FROM im_quick_reply WHERE user_id = #{userId}")
    int countByUserId(@Param("userId") Long userId);

    /**
     * 获取用户最大排序值
     */
    @Select("SELECT COALESCE(MAX(sort_order), 0) FROM im_quick_reply WHERE user_id = #{userId}")
    int getMaxSortOrder(@Param("userId") Long userId);
}
