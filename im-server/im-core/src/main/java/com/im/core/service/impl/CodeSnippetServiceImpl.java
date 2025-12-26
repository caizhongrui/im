package com.im.core.service.impl;

import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import com.im.core.dto.request.SendCodeMessageRequest;
import com.im.core.dto.response.CodeSnippetResponse;
import com.im.core.dto.response.MessageResponse;
import com.im.core.entity.CodeSnippet;
import com.im.core.entity.Message;
import com.im.core.entity.User;
import com.im.core.mapper.CodeSnippetMapper;
import com.im.core.mapper.MessageMapper;
import com.im.core.mapper.UserMapper;
import com.im.core.service.CodeSnippetService;
import com.im.core.service.ConversationService;
import com.im.core.service.MessagePushService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 代码片段服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CodeSnippetServiceImpl implements CodeSnippetService {

    private final CodeSnippetMapper codeSnippetMapper;
    private final MessageMapper messageMapper;
    private final UserMapper userMapper;
    private final ConversationService conversationService;
    private final MessagePushService messagePushService;

    @Override
    @Transactional
    public MessageResponse sendCodeMessage(Long senderId, SendCodeMessageRequest request) {
        // 检查是否是会话成员
        if (!conversationService.isMember(senderId, request.getConversationId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该会话的成员");
        }

        // 创建消息
        Message message = new Message();
        message.setConversationId(request.getConversationId());
        message.setSenderId(senderId);
        message.setType(Message.TYPE_CODE);
        // 消息内容存储 JSON 格式的代码信息（供前端直接使用）
        String codeJson = String.format(
            "{\"language\":\"%s\",\"code\":%s,\"title\":%s}",
            escapeJson(request.getLanguage().toLowerCase()),
            toJsonString(request.getCode()),
            request.getTitle() != null ? toJsonString(request.getTitle()) : "null"
        );
        message.setContent(codeJson);
        message.setReplyToId(request.getReplyToId());
        message.setAtUserIds(request.getAtUserIds());
        message.setStatus(Message.STATUS_SENT);
        message.setSendTime(LocalDateTime.now());
        message.setCreatedAt(LocalDateTime.now());
        message.setUpdatedAt(LocalDateTime.now());
        messageMapper.insert(message);

        // 创建代码片段
        CodeSnippet snippet = new CodeSnippet();
        snippet.setMessageId(message.getId());
        snippet.setLanguage(request.getLanguage().toLowerCase());
        snippet.setCode(request.getCode());
        snippet.setTitle(request.getTitle());
        snippet.setFileName(request.getFileName());
        snippet.setCreatedAt(LocalDateTime.now());
        snippet.setUpdatedAt(LocalDateTime.now());
        codeSnippetMapper.insert(snippet);

        // 更新会话最后一条消息
        conversationService.updateLastMessage(request.getConversationId(), message.getId());

        // 获取发送者信息
        User sender = userMapper.selectById(senderId);

        // 构建响应
        MessageResponse response = MessageResponse.fromEntity(message,
                sender != null ? sender.getNickname() : null,
                sender != null ? sender.getAvatar() : null);

        // 推送消息
        List<Long> memberIds = conversationService.getConversationMemberIds(request.getConversationId());
        messagePushService.pushMessage(response, memberIds);

        log.info("代码消息发送成功: conversationId={}, messageId={}, language={}",
                request.getConversationId(), message.getId(), request.getLanguage());

        return response;
    }

    @Override
    public CodeSnippetResponse getCodeSnippet(Long messageId) {
        CodeSnippet snippet = codeSnippetMapper.findByMessageId(messageId);
        if (snippet == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "代码片段不存在");
        }
        return CodeSnippetResponse.fromEntity(snippet);
    }

    @Override
    public String[] getSupportedLanguages() {
        return CodeSnippet.SUPPORTED_LANGUAGES;
    }

    /**
     * 转义 JSON 字符串中的特殊字符
     */
    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }

    /**
     * 将字符串转换为 JSON 字符串格式（带引号）
     */
    private String toJsonString(String str) {
        if (str == null) return "null";
        return "\"" + escapeJson(str) + "\"";
    }
}
