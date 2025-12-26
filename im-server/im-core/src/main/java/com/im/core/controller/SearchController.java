package com.im.core.controller;

import com.im.common.result.Result;
import com.im.core.dto.request.SearchMessageRequest;
import com.im.core.dto.response.SearchResultResponse;
import com.im.core.security.UserPrincipal;
import com.im.core.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 搜索控制器
 */
@RestController
@RequestMapping("/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    /**
     * 搜索消息
     */
    @PostMapping("/messages")
    public Result<SearchResultResponse> searchMessages(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestBody SearchMessageRequest request) {
        SearchResultResponse response = searchService.searchMessages(principal.getId(), request);
        return Result.success(response);
    }

    /**
     * 简单搜索（GET方式）
     */
    @GetMapping("/messages")
    public Result<SearchResultResponse> searchMessagesSimple(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam String keyword,
            @RequestParam(required = false) Long conversationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        SearchMessageRequest request = new SearchMessageRequest();
        request.setKeyword(keyword);
        request.setConversationId(conversationId);
        request.setPage(page);
        request.setSize(size);

        SearchResultResponse response = searchService.searchMessages(principal.getId(), request);
        return Result.success(response);
    }

    /**
     * 重建索引（管理员接口）
     */
    @PostMapping("/rebuild")
    public Result<Void> rebuildIndex() {
        searchService.rebuildIndex();
        return Result.success();
    }
}
