package com.im.admin.dto.request;

import lombok.Data;

/**
 * 文件查询请求
 */
@Data
public class FileQueryRequest {

    /**
     * 页码
     */
    private Integer page = 1;

    /**
     * 每页数量
     */
    private Integer size = 20;

    /**
     * 原始文件名
     */
    private String originalName;

    /**
     * 文件类型
     */
    private String type;

    /**
     * 上传者ID
     */
    private Long uploaderId;

    /**
     * 状态
     */
    private String status;

    /**
     * 开始时间
     */
    private String startTime;

    /**
     * 结束时间
     */
    private String endTime;
}
