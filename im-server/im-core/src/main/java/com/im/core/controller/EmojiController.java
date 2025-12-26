package com.im.core.controller;

import com.im.common.result.Result;
import com.im.core.dto.response.EmojiResponse;
import com.im.core.service.EmojiService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 表情包控制器
 */
@RestController
@RequestMapping("/emojis")
@RequiredArgsConstructor
public class EmojiController {

    private final EmojiService emojiService;

    /**
     * 获取所有表情
     */
    @GetMapping
    public Result<List<EmojiResponse>> getAllEmojis() {
        List<EmojiResponse> emojis = emojiService.getAllEmojis();
        return Result.success(emojis);
    }

    /**
     * 按分类获取表情
     */
    @GetMapping("/category/{category}")
    public Result<List<EmojiResponse>> getEmojisByCategory(@PathVariable String category) {
        List<EmojiResponse> emojis = emojiService.getEmojisByCategory(category);
        return Result.success(emojis);
    }

    /**
     * 获取所有分类
     */
    @GetMapping("/categories")
    public Result<List<String>> getAllCategories() {
        List<String> categories = emojiService.getAllCategories();
        return Result.success(categories);
    }

    /**
     * 按分类分组获取表情
     */
    @GetMapping("/grouped")
    public Result<Map<String, List<EmojiResponse>>> getEmojisGroupByCategory() {
        Map<String, List<EmojiResponse>> grouped = emojiService.getEmojisGroupByCategory();
        return Result.success(grouped);
    }

    /**
     * 获取表情详情
     */
    @GetMapping("/{emojiId}")
    public Result<EmojiResponse> getEmoji(@PathVariable Long emojiId) {
        EmojiResponse emoji = emojiService.getEmoji(emojiId);
        return Result.success(emoji);
    }
}
