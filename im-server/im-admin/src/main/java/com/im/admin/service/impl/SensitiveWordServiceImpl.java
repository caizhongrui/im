package com.im.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.im.admin.dto.request.SensitiveWordRequest;
import com.im.admin.dto.response.PageResponse;
import com.im.admin.entity.SensitiveWord;
import com.im.admin.mapper.SensitiveWordMapper;
import com.im.admin.service.SensitiveWordService;
import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 敏感词服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SensitiveWordServiceImpl implements SensitiveWordService {

    private final SensitiveWordMapper sensitiveWordMapper;

    // 敏感词缓存
    private final Map<String, SensitiveWord> wordCache = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        refreshCache();
    }

    @Override
    public PageResponse<SensitiveWord> queryWords(String keyword, String category, int page, int size) {
        LambdaQueryWrapper<SensitiveWord> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(keyword)) {
            wrapper.like(SensitiveWord::getWord, "%" + keyword + "%");
        }

        if (StringUtils.hasText(category)) {
            wrapper.eq(SensitiveWord::getCategory, category);
        }

        wrapper.orderByDesc(SensitiveWord::getCreatedAt);

        Page<SensitiveWord> pageParam = new Page<>(page, size);
        IPage<SensitiveWord> result = sensitiveWordMapper.selectPage(pageParam, wrapper);

        return PageResponse.of(result.getRecords(), result.getTotal(), page, size);
    }

    @Override
    public List<SensitiveWord> getAllEnabledWords() {
        return sensitiveWordMapper.selectAllEnabled();
    }

    @Override
    @Transactional
    public void addWord(SensitiveWordRequest request) {
        // 检查是否已存在
        LambdaQueryWrapper<SensitiveWord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SensitiveWord::getWord, request.getWord());
        if (sensitiveWordMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "敏感词已存在");
        }

        SensitiveWord word = new SensitiveWord();
        word.setWord(request.getWord());
        word.setCategory(request.getCategory());
        word.setHandleType(request.getHandleType());
        word.setReplacement(request.getReplacement());
        word.setEnabled(request.getEnabled());
        sensitiveWordMapper.insert(word);

        // 更新缓存
        if (Boolean.TRUE.equals(request.getEnabled())) {
            wordCache.put(request.getWord(), word);
        }

        log.info("添加敏感词: word={}", request.getWord());
    }

    @Override
    @Transactional
    public void batchAddWords(List<SensitiveWordRequest> requests) {
        for (SensitiveWordRequest request : requests) {
            try {
                addWord(request);
            } catch (BusinessException e) {
                log.warn("敏感词已存在: {}", request.getWord());
            }
        }
    }

    @Override
    @Transactional
    public void updateWord(Long id, SensitiveWordRequest request) {
        SensitiveWord word = sensitiveWordMapper.selectById(id);
        if (word == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "敏感词不存在");
        }

        String oldWord = word.getWord();

        word.setWord(request.getWord());
        word.setCategory(request.getCategory());
        word.setHandleType(request.getHandleType());
        word.setReplacement(request.getReplacement());
        word.setEnabled(request.getEnabled());
        sensitiveWordMapper.updateById(word);

        // 更新缓存
        wordCache.remove(oldWord);
        if (Boolean.TRUE.equals(request.getEnabled())) {
            wordCache.put(request.getWord(), word);
        }

        log.info("更新敏感词: id={}", id);
    }

    @Override
    @Transactional
    public void deleteWord(Long id) {
        SensitiveWord word = sensitiveWordMapper.selectById(id);
        if (word == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "敏感词不存在");
        }

        sensitiveWordMapper.deleteById(id);
        wordCache.remove(word.getWord());

        log.info("删除敏感词: id={}", id);
    }

    @Override
    @Transactional
    public void batchDeleteWords(List<Long> ids) {
        for (Long id : ids) {
            SensitiveWord word = sensitiveWordMapper.selectById(id);
            if (word != null) {
                wordCache.remove(word.getWord());
            }
        }
        sensitiveWordMapper.deleteBatchIds(ids);

        log.info("批量删除敏感词: ids={}", ids);
    }

    @Override
    @Transactional
    public void enableWord(Long id) {
        SensitiveWord word = sensitiveWordMapper.selectById(id);
        if (word == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "敏感词不存在");
        }

        word.setEnabled(true);
        sensitiveWordMapper.updateById(word);
        wordCache.put(word.getWord(), word);

        log.info("启用敏感词: id={}", id);
    }

    @Override
    @Transactional
    public void disableWord(Long id) {
        SensitiveWord word = sensitiveWordMapper.selectById(id);
        if (word == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "敏感词不存在");
        }

        word.setEnabled(false);
        sensitiveWordMapper.updateById(word);
        wordCache.remove(word.getWord());

        log.info("禁用敏感词: id={}", id);
    }

    @Override
    public List<String> detectSensitiveWords(String text) {
        if (!StringUtils.hasText(text)) {
            return Collections.emptyList();
        }

        List<String> detected = new ArrayList<>();
        for (String word : wordCache.keySet()) {
            if (text.contains(word)) {
                detected.add(word);
            }
        }
        return detected;
    }

    @Override
    public String filterSensitiveWords(String text) {
        if (!StringUtils.hasText(text)) {
            return text;
        }

        String result = text;
        for (Map.Entry<String, SensitiveWord> entry : wordCache.entrySet()) {
            String word = entry.getKey();
            SensitiveWord config = entry.getValue();

            if (result.contains(word)) {
                String handleType = config.getHandleType();
                if ("replace".equals(handleType)) {
                    String replacement = config.getReplacement();
                    if (replacement == null) {
                        replacement = "***";
                    }
                    result = result.replace(word, replacement);
                } else if ("block".equals(handleType)) {
                    // 阻止发送时由调用方处理
                }
                // warn 类型不做处理
            }
        }
        return result;
    }

    @Override
    public Map<String, Long> getWordStats() {
        Map<String, Long> stats = new HashMap<>();

        // 总数
        stats.put("total", sensitiveWordMapper.selectCount(null));

        // 按分类统计
        for (String category : Arrays.asList("politics", "porn", "ads", "abuse", "other")) {
            LambdaQueryWrapper<SensitiveWord> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SensitiveWord::getCategory, category);
            stats.put(category, sensitiveWordMapper.selectCount(wrapper));
        }

        // 启用数
        LambdaQueryWrapper<SensitiveWord> enabledWrapper = new LambdaQueryWrapper<>();
        enabledWrapper.eq(SensitiveWord::getEnabled, true);
        stats.put("enabled", sensitiveWordMapper.selectCount(enabledWrapper));

        return stats;
    }

    @Override
    public void refreshCache() {
        log.info("刷新敏感词缓存...");

        wordCache.clear();

        List<SensitiveWord> words = sensitiveWordMapper.selectAllEnabled();
        for (SensitiveWord word : words) {
            wordCache.put(word.getWord(), word);
        }

        log.info("敏感词缓存刷新完成，共 {} 条敏感词", words.size());
    }
}
