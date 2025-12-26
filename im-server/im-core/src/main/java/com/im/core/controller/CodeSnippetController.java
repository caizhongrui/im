package com.im.core.controller;

import com.im.common.result.Result;
import com.im.core.dto.request.SendCodeMessageRequest;
import com.im.core.dto.response.CodeSnippetResponse;
import com.im.core.dto.response.MessageResponse;
import com.im.core.security.UserPrincipal;
import com.im.core.service.CodeSnippetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 代码片段控制器
 */
@RestController
@RequestMapping("/code")
@RequiredArgsConstructor
public class CodeSnippetController {

    private final CodeSnippetService codeSnippetService;

    /**
     * 发送代码消息
     */
    @PostMapping("/send")
    public Result<MessageResponse> sendCodeMessage(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody SendCodeMessageRequest request) {
        MessageResponse response = codeSnippetService.sendCodeMessage(principal.getId(), request);
        return Result.success(response);
    }

    /**
     * 获取代码片段
     */
    @GetMapping("/message/{messageId}")
    public Result<CodeSnippetResponse> getCodeSnippet(@PathVariable Long messageId) {
        CodeSnippetResponse response = codeSnippetService.getCodeSnippet(messageId);
        return Result.success(response);
    }

    /**
     * 获取支持的语言列表
     */
    @GetMapping("/languages")
    public Result<String[]> getSupportedLanguages() {
        String[] languages = codeSnippetService.getSupportedLanguages();
        return Result.success(languages);
    }
}
