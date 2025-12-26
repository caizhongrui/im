package com.im.core.service;

import com.im.core.dto.request.CreateQuickReplyRequest;
import com.im.core.dto.response.QuickReplyResponse;

import java.util.List;

/**
 * 快捷回复服务接口
 */
public interface QuickReplyService {

    /**
     * 获取用户的快捷回复列表
     *
     * @param userId 用户ID
     * @return 快捷回复列表
     */
    List<QuickReplyResponse> getUserQuickReplies(Long userId);

    /**
     * 添加快捷回复
     *
     * @param userId  用户ID
     * @param request 创建请求
     * @return 快捷回复详情
     */
    QuickReplyResponse addQuickReply(Long userId, CreateQuickReplyRequest request);

    /**
     * 更新快捷回复
     *
     * @param userId       用户ID
     * @param quickReplyId 快捷回复ID
     * @param content      新内容
     * @param sortOrder    新排序
     * @return 快捷回复详情
     */
    QuickReplyResponse updateQuickReply(Long userId, Long quickReplyId, String content, Integer sortOrder);

    /**
     * 删除快捷回复
     *
     * @param userId       用户ID
     * @param quickReplyId 快捷回复ID
     */
    void deleteQuickReply(Long userId, Long quickReplyId);

    /**
     * 调整快捷回复排序
     *
     * @param userId       用户ID
     * @param quickReplyId 快捷回复ID
     * @param newSortOrder 新排序值
     */
    void updateSortOrder(Long userId, Long quickReplyId, Integer newSortOrder);
}
