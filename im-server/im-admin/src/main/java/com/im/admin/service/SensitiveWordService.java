package com.im.admin.service;

import com.im.admin.dto.request.SensitiveWordRequest;
import com.im.admin.dto.response.PageResponse;
import com.im.admin.entity.SensitiveWord;

import java.util.List;
import java.util.Map;

/**
 * 敏感词服务接口
 */
public interface SensitiveWordService {

    /**
     * 分页查询敏感词
     */
    PageResponse<SensitiveWord> queryWords(String keyword, String category, int page, int size);

    /**
     * 获取所有启用的敏感词
     */
    List<SensitiveWord> getAllEnabledWords();

    /**
     * 添加敏感词
     */
    void addWord(SensitiveWordRequest request);

    /**
     * 批量添加敏感词
     */
    void batchAddWords(List<SensitiveWordRequest> requests);

    /**
     * 更新敏感词
     */
    void updateWord(Long id, SensitiveWordRequest request);

    /**
     * 删除敏感词
     */
    void deleteWord(Long id);

    /**
     * 批量删除敏感词
     */
    void batchDeleteWords(List<Long> ids);

    /**
     * 启用敏感词
     */
    void enableWord(Long id);

    /**
     * 禁用敏感词
     */
    void disableWord(Long id);

    /**
     * 检测文本中的敏感词
     */
    List<String> detectSensitiveWords(String text);

    /**
     * 过滤文本中的敏感词
     */
    String filterSensitiveWords(String text);

    /**
     * 获取敏感词统计
     */
    Map<String, Long> getWordStats();

    /**
     * 刷新敏感词缓存
     */
    void refreshCache();
}
