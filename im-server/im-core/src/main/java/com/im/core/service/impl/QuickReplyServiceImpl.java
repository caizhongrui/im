package com.im.core.service.impl;

import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import com.im.core.dto.request.CreateQuickReplyRequest;
import com.im.core.dto.response.QuickReplyResponse;
import com.im.domain.entity.QuickReply;
import com.im.domain.mapper.QuickReplyMapper;
import com.im.core.service.QuickReplyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 快捷回复服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QuickReplyServiceImpl implements QuickReplyService {

    private final QuickReplyMapper quickReplyMapper;

    /**
     * 最大快捷回复数量限制
     */
    private static final int MAX_QUICK_REPLIES = 50;

    @Override
    public List<QuickReplyResponse> getUserQuickReplies(Long userId) {
        List<QuickReply> quickReplies = quickReplyMapper.findByUserId(userId);
        return quickReplies.stream()
                .map(QuickReplyResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public QuickReplyResponse addQuickReply(Long userId, CreateQuickReplyRequest request) {
        // 检查数量限制
        int currentCount = quickReplyMapper.countByUserId(userId);
        if (currentCount >= MAX_QUICK_REPLIES) {
            throw new BusinessException(ResultCode.OPERATION_NOT_ALLOWED,
                    "快捷回复数量已达上限（" + MAX_QUICK_REPLIES + "个）");
        }

        QuickReply quickReply = new QuickReply();
        quickReply.setUserId(userId);
        quickReply.setContent(request.getContent());

        // 设置排序值
        if (request.getSortOrder() != null) {
            quickReply.setSortOrder(request.getSortOrder());
        } else {
            // 默认排在最后
            int maxSort = quickReplyMapper.getMaxSortOrder(userId);
            quickReply.setSortOrder(maxSort + 1);
        }

        quickReply.setCreatedAt(LocalDateTime.now());
        quickReplyMapper.insert(quickReply);

        log.info("添加快捷回复成功: userId={}, id={}", userId, quickReply.getId());
        return QuickReplyResponse.fromEntity(quickReply);
    }

    @Override
    public QuickReplyResponse updateQuickReply(Long userId, Long quickReplyId, String content, Integer sortOrder) {
        QuickReply quickReply = quickReplyMapper.selectById(quickReplyId);
        if (quickReply == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "快捷回复不存在");
        }

        // 验证所有权
        if (!quickReply.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权修改此快捷回复");
        }

        boolean updated = false;
        if (content != null && !content.isBlank()) {
            quickReply.setContent(content);
            updated = true;
        }
        if (sortOrder != null) {
            quickReply.setSortOrder(sortOrder);
            updated = true;
        }

        if (updated) {
            quickReplyMapper.updateById(quickReply);
            log.info("更新快捷回复成功: userId={}, id={}", userId, quickReplyId);
        }

        return QuickReplyResponse.fromEntity(quickReply);
    }

    @Override
    public void deleteQuickReply(Long userId, Long quickReplyId) {
        QuickReply quickReply = quickReplyMapper.selectById(quickReplyId);
        if (quickReply == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "快捷回复不存在");
        }

        // 验证所有权
        if (!quickReply.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权删除此快捷回复");
        }

        quickReplyMapper.deleteById(quickReplyId);
        log.info("删除快捷回复成功: userId={}, id={}", userId, quickReplyId);
    }

    @Override
    public void updateSortOrder(Long userId, Long quickReplyId, Integer newSortOrder) {
        QuickReply quickReply = quickReplyMapper.selectById(quickReplyId);
        if (quickReply == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "快捷回复不存在");
        }

        // 验证所有权
        if (!quickReply.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权修改此快捷回复");
        }

        quickReply.setSortOrder(newSortOrder);
        quickReplyMapper.updateById(quickReply);
        log.info("更新快捷回复排序成功: userId={}, id={}, newSortOrder={}", userId, quickReplyId, newSortOrder);
    }
}
