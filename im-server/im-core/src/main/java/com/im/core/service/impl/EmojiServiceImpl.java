package com.im.core.service.impl;

import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import com.im.core.dto.response.EmojiResponse;
import com.im.domain.entity.Emoji;
import com.im.domain.mapper.EmojiMapper;
import com.im.core.service.EmojiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 表情包服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmojiServiceImpl implements EmojiService {

    private final EmojiMapper emojiMapper;

    @Override
    @Cacheable(value = "emojis", key = "'all'")
    public List<EmojiResponse> getAllEmojis() {
        List<Emoji> emojis = emojiMapper.findAllOrderByCategoryAndSort();
        return emojis.stream()
                .map(EmojiResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "emojis", key = "#category")
    public List<EmojiResponse> getEmojisByCategory(String category) {
        List<Emoji> emojis = emojiMapper.findByCategory(category);
        return emojis.stream()
                .map(EmojiResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Cacheable(value = "emojis", key = "'categories'")
    public List<String> getAllCategories() {
        return emojiMapper.findAllCategories();
    }

    @Override
    @Cacheable(value = "emojis", key = "'grouped'")
    public Map<String, List<EmojiResponse>> getEmojisGroupByCategory() {
        List<Emoji> allEmojis = emojiMapper.findAllOrderByCategoryAndSort();

        // 使用 LinkedHashMap 保持分类顺序
        Map<String, List<EmojiResponse>> grouped = new LinkedHashMap<>();

        for (Emoji emoji : allEmojis) {
            String category = emoji.getCategory();
            grouped.computeIfAbsent(category, k -> new ArrayList<>())
                    .add(EmojiResponse.fromEntity(emoji));
        }

        return grouped;
    }

    @Override
    public EmojiResponse getEmoji(Long emojiId) {
        Emoji emoji = emojiMapper.selectById(emojiId);
        if (emoji == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "表情不存在");
        }
        return EmojiResponse.fromEntity(emoji);
    }

    @Override
    @CacheEvict(value = "emojis", allEntries = true)
    public EmojiResponse addEmoji(String name, String url, String category, Integer sortOrder) {
        Emoji emoji = new Emoji();
        emoji.setName(name);
        emoji.setUrl(url);
        emoji.setCategory(category != null ? category : Emoji.CATEGORY_DEFAULT);
        emoji.setSortOrder(sortOrder != null ? sortOrder : 0);
        emoji.setCreatedAt(LocalDateTime.now());
        emojiMapper.insert(emoji);

        log.info("添加表情成功: id={}, name={}", emoji.getId(), name);
        return EmojiResponse.fromEntity(emoji);
    }

    @Override
    @CacheEvict(value = "emojis", allEntries = true)
    public void deleteEmoji(Long emojiId) {
        Emoji emoji = emojiMapper.selectById(emojiId);
        if (emoji == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "表情不存在");
        }

        emojiMapper.deleteById(emojiId);
        log.info("删除表情成功: id={}, name={}", emojiId, emoji.getName());
    }
}
