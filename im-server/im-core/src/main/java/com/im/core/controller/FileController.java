package com.im.core.controller;

import com.im.common.result.Result;
import com.im.core.dto.request.InitUploadRequest;
import com.im.core.dto.response.FileResponse;
import com.im.core.dto.response.InitUploadResponse;
import com.im.core.security.UserPrincipal;
import com.im.core.service.FileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件控制器
 */
@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    /**
     * 初始化分片上传
     */
    @PostMapping("/init")
    public Result<InitUploadResponse> initUpload(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody InitUploadRequest request) {
        InitUploadResponse response = fileService.initUpload(principal.getId(), request);
        return Result.success(response);
    }

    /**
     * 上传分片
     */
    @PostMapping("/{fileId}/chunks/{chunkIndex}")
    public Result<Void> uploadChunk(
            @PathVariable Long fileId,
            @PathVariable Integer chunkIndex,
            @RequestBody byte[] data) {
        fileService.uploadChunk(fileId, chunkIndex, data);
        return Result.success();
    }

    /**
     * 合并分片完成上传
     */
    @PostMapping("/{fileId}/merge")
    public Result<FileResponse> mergeChunks(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long fileId) {
        FileResponse response = fileService.mergeChunks(principal.getId(), fileId);
        return Result.success(response);
    }

    /**
     * 简单上传（小文件）
     */
    @PostMapping("/upload")
    public Result<FileResponse> uploadFile(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam("file") MultipartFile file) {
        FileResponse response = fileService.uploadFile(principal.getId(), file);
        return Result.success(response);
    }

    /**
     * 获取文件信息
     */
    @GetMapping("/{fileId}")
    public Result<FileResponse> getFile(@PathVariable Long fileId) {
        FileResponse response = fileService.getFile(fileId);
        return Result.success(response);
    }

    /**
     * 获取文件下载URL
     */
    @GetMapping("/{fileId}/download")
    public Result<String> getDownloadUrl(@PathVariable Long fileId) {
        String url = fileService.getDownloadUrl(fileId);
        return Result.success(url);
    }

    /**
     * 获取文件预览URL
     */
    @GetMapping("/{fileId}/preview")
    public Result<String> getPreviewUrl(@PathVariable Long fileId) {
        String url = fileService.getPreviewUrl(fileId);
        return Result.success(url);
    }

    /**
     * 删除文件
     */
    @DeleteMapping("/{fileId}")
    public Result<Void> deleteFile(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long fileId) {
        fileService.deleteFile(principal.getId(), fileId);
        return Result.success();
    }

    /**
     * 检查文件是否存在（秒传）
     */
    @GetMapping("/check")
    public Result<FileResponse> checkFileExists(@RequestParam String md5) {
        FileResponse response = fileService.checkFileExists(md5);
        return Result.success(response);
    }
}
