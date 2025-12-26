package com.im.core.service;

import com.im.core.dto.response.GroupFileResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 群组共享文件服务接口
 */
public interface GroupFileService {

    /**
     * 上传文件到群组
     *
     * @param userId  上传者ID
     * @param groupId 群组ID
     * @param file    文件
     * @param description 文件描述（可选）
     * @return 群文件响应
     */
    GroupFileResponse uploadFile(Long userId, Long groupId, MultipartFile file, String description);

    /**
     * 获取群组文件列表
     *
     * @param userId  用户ID
     * @param groupId 群组ID
     * @return 群文件列表
     */
    List<GroupFileResponse> getGroupFiles(Long userId, Long groupId);

    /**
     * 获取群文件详情（包含下载URL）
     *
     * @param userId      用户ID
     * @param groupId     群组ID
     * @param groupFileId 群文件ID
     * @return 群文件响应
     */
    GroupFileResponse getGroupFile(Long userId, Long groupId, Long groupFileId);

    /**
     * 获取文件下载URL并增加下载计数
     *
     * @param userId      用户ID
     * @param groupId     群组ID
     * @param groupFileId 群文件ID
     * @return 文件下载URL
     */
    String getDownloadUrl(Long userId, Long groupId, Long groupFileId);

    /**
     * 删除群文件
     *
     * @param userId      用户ID
     * @param groupId     群组ID
     * @param groupFileId 群文件ID
     */
    void deleteFile(Long userId, Long groupId, Long groupFileId);

    /**
     * 根据会话ID获取群组文件列表
     *
     * @param userId         用户ID
     * @param conversationId 会话ID
     * @return 群文件列表
     */
    List<GroupFileResponse> getGroupFilesByConversationId(Long userId, Long conversationId);

    /**
     * 根据会话ID上传文件到群组
     *
     * @param userId         用户ID
     * @param conversationId 会话ID
     * @param file           文件
     * @param description    文件描述（可选）
     * @return 群文件响应
     */
    GroupFileResponse uploadFileByConversationId(Long userId, Long conversationId, MultipartFile file, String description);

    /**
     * 根据会话ID删除群文件
     *
     * @param userId         用户ID
     * @param conversationId 会话ID
     * @param groupFileId    群文件ID
     */
    void deleteFileByConversationId(Long userId, Long conversationId, Long groupFileId);

    /**
     * 根据会话ID获取文件下载URL
     *
     * @param userId         用户ID
     * @param conversationId 会话ID
     * @param groupFileId    群文件ID
     * @return 文件下载URL
     */
    String getDownloadUrlByConversationId(Long userId, Long conversationId, Long groupFileId);
}
