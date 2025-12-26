package com.im.core.service;

import com.im.core.dto.request.SendCodeMessageRequest;
import com.im.core.dto.response.CodeSnippetResponse;
import com.im.core.dto.response.MessageResponse;

/**
 * 代码片段服务接口
 */
public interface CodeSnippetService {

    /**
     * 发送代码消息
     */
    MessageResponse sendCodeMessage(Long senderId, SendCodeMessageRequest request);

    /**
     * 获取代码片段
     */
    CodeSnippetResponse getCodeSnippet(Long messageId);

    /**
     * 获取支持的语言列表
     */
    String[] getSupportedLanguages();
}
