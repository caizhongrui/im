package com.im.core.service;

import com.im.core.dto.response.EmojiResponse;

import java.util.List;
import java.util.Map;

/**
 * 表情包服务接口
 */
public interface EmojiService {

    /**
     * 获取所有表情
     *
     * @return 表情列表
     */
    List<EmojiResponse> getAllEmojis();

    /**
     * 按分类获取表情
     *
     * @param category 分类
     * @return 表情列表
     */
    List<EmojiResponse> getEmojisByCategory(String category);

    /**
     * 获取所有分类
     *
     * @return 分类列表
     */
    List<String> getAllCategories();

    /**
     * 按分类分组获取表情
     *
     * @return 分类 -> 表情列表映射
     */
    Map<String, List<EmojiResponse>> getEmojisGroupByCategory();

    /**
     * 获取表情详情
     *
     * @param emojiId 表情ID
     * @return 表情详情
     */
    EmojiResponse getEmoji(Long emojiId);

    /**
     * 添加表情（管理员）
     *
     * @param name      表情名称
     * @param url       表情URL
     * @param category  分类
     * @param sortOrder 排序
     * @return 表情详情
     */
    EmojiResponse addEmoji(String name, String url, String category, Integer sortOrder);

    /**
     * 删除表情（管理员）
     *
     * @param emojiId 表情ID
     */
    void deleteEmoji(Long emojiId);
}
