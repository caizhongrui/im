package com.im.core.controller;

import com.im.common.result.Result;
import com.im.core.dto.response.GroupFileResponse;
import com.im.core.security.UserPrincipal;
import com.im.core.service.GroupFileService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 群组共享文件控制器
 */
@RestController
@RequestMapping("/groups")
@RequiredArgsConstructor
public class GroupFileController {

    private final GroupFileService groupFileService;

    /**
     * 上传文件到群组（通过群组ID）
     */
    @PostMapping("/{groupId}/files")
    public Result<GroupFileResponse> uploadFile(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long groupId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "description", required = false) String description) {
        GroupFileResponse response = groupFileService.uploadFile(principal.getId(), groupId, file, description);
        return Result.success(response);
    }

    /**
     * 获取群组文件列表（通过群组ID）
     */
    @GetMapping("/{groupId}/files")
    public Result<List<GroupFileResponse>> getGroupFiles(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long groupId) {
        List<GroupFileResponse> files = groupFileService.getGroupFiles(principal.getId(), groupId);
        return Result.success(files);
    }

    /**
     * 获取群文件详情（通过群组ID）
     */
    @GetMapping("/{groupId}/files/{fileId}")
    public Result<GroupFileResponse> getGroupFile(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long groupId,
            @PathVariable Long fileId) {
        GroupFileResponse response = groupFileService.getGroupFile(principal.getId(), groupId, fileId);
        return Result.success(response);
    }

    /**
     * 获取文件下载URL（通过群组ID）
     */
    @GetMapping("/{groupId}/files/{fileId}/download")
    public Result<String> getDownloadUrl(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long groupId,
            @PathVariable Long fileId) {
        String url = groupFileService.getDownloadUrl(principal.getId(), groupId, fileId);
        return Result.success(url);
    }

    /**
     * 删除群文件（通过群组ID）
     */
    @DeleteMapping("/{groupId}/files/{fileId}")
    public Result<Void> deleteFile(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long groupId,
            @PathVariable Long fileId) {
        groupFileService.deleteFile(principal.getId(), groupId, fileId);
        return Result.success();
    }

    /**
     * 上传文件到群组（通过会话ID）
     */
    @PostMapping("/conversation/{conversationId}/files")
    public Result<GroupFileResponse> uploadFileByConversationId(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long conversationId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "description", required = false) String description) {
        GroupFileResponse response = groupFileService.uploadFileByConversationId(principal.getId(), conversationId, file, description);
        return Result.success(response);
    }

    /**
     * 获取群组文件列表（通过会话ID）
     */
    @GetMapping("/conversation/{conversationId}/files")
    public Result<List<GroupFileResponse>> getGroupFilesByConversationId(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long conversationId) {
        List<GroupFileResponse> files = groupFileService.getGroupFilesByConversationId(principal.getId(), conversationId);
        return Result.success(files);
    }

    /**
     * 获取文件下载URL（通过会话ID）
     */
    @GetMapping("/conversation/{conversationId}/files/{fileId}/download")
    public Result<String> getDownloadUrlByConversationId(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long conversationId,
            @PathVariable Long fileId) {
        String url = groupFileService.getDownloadUrlByConversationId(principal.getId(), conversationId, fileId);
        return Result.success(url);
    }

    /**
     * 删除群文件（通过会话ID）
     */
    @DeleteMapping("/conversation/{conversationId}/files/{fileId}")
    public Result<Void> deleteFileByConversationId(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long conversationId,
            @PathVariable Long fileId) {
        groupFileService.deleteFileByConversationId(principal.getId(), conversationId, fileId);
        return Result.success();
    }
}
