package com.im.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.im.domain.entity.Emoji;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 表情包Mapper
 */
@Mapper
public interface EmojiMapper extends BaseMapper<Emoji> {

    /**
     * 查询所有表情（按分类和排序）
     */
    @Select("SELECT * FROM im_emoji ORDER BY category, sort_order, id")
    List<Emoji> findAllOrderByCategoryAndSort();

    /**
     * 按分类查询表情
     */
    @Select("SELECT * FROM im_emoji WHERE category = #{category} ORDER BY sort_order, id")
    List<Emoji> findByCategory(String category);

    /**
     * 查询所有分类
     */
    @Select("SELECT DISTINCT category FROM im_emoji ORDER BY category")
    List<String> findAllCategories();
}
