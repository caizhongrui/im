package com.im.admin.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * 分页响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> {

    /**
     * 数据列表
     */
    private List<T> list;

    /**
     * 总记录数
     */
    private Long total;

    /**
     * 当前页码
     */
    private Integer page;

    /**
     * 每页大小
     */
    private Integer size;

    /**
     * 总页数
     */
    private Integer totalPages;

    /**
     * 创建分页响应
     */
    public static <T> PageResponse<T> of(List<T> list, long total, int page, int size) {
        int totalPages = (int) Math.ceil((double) total / size);
        return PageResponse.<T>builder()
                .list(list)
                .total(total)
                .page(page)
                .size(size)
                .totalPages(totalPages)
                .build();
    }

    /**
     * 从 MyBatis-Plus IPage 创建分页响应
     */
    public static <T> PageResponse<T> of(IPage<T> iPage) {
        return PageResponse.<T>builder()
                .list(iPage.getRecords())
                .total(iPage.getTotal())
                .page((int) iPage.getCurrent())
                .size((int) iPage.getSize())
                .totalPages((int) iPage.getPages())
                .build();
    }
}
