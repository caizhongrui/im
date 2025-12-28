package com.im.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.im.admin.dto.request.FileQueryRequest;
import com.im.admin.dto.response.FileDetailResponse;
import com.im.admin.dto.response.FileStatsResponse;

/**
 * 管理员文件服务
 */
public interface AdminFileService {

    /**
     * 分页查询文件
     */
    IPage<FileDetailResponse> queryFiles(FileQueryRequest request);

    /**
     * 获取文件详情
     */
    FileDetailResponse getById(Long id);

    /**
     * 删除文件
     */
    void deleteFile(Long id);

    /**
     * 获取文件统计
     */
    FileStatsResponse getStats();
}
