package com.im.core.service;

import com.im.core.dto.request.InitUploadRequest;
import com.im.core.dto.response.FileResponse;
import com.im.core.dto.response.InitUploadResponse;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件服务接口
 */
public interface FileService {

    /**
     * 初始化上传（支持秒传和分片）
     */
    InitUploadResponse initUpload(Long userId, InitUploadRequest request);

    /**
     * 上传分片
     */
    void uploadChunk(Long fileId, Integer chunkIndex, byte[] data);

    /**
     * 合并分片完成上传
     */
    FileResponse mergeChunks(Long userId, Long fileId);

    /**
     * 简单上传（小文件直接上传）
     */
    FileResponse uploadFile(Long userId, MultipartFile file);

    /**
     * 获取文件信息
     */
    FileResponse getFile(Long fileId);

    /**
     * 获取文件下载URL
     */
    String getDownloadUrl(Long fileId);

    /**
     * 获取文件预览URL
     */
    String getPreviewUrl(Long fileId);

    /**
     * 删除文件
     */
    void deleteFile(Long userId, Long fileId);

    /**
     * 检查文件是否存在（秒传检查）
     */
    FileResponse checkFileExists(String md5);
}
