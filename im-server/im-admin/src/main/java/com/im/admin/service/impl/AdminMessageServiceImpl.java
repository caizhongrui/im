package com.im.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.im.admin.dto.request.MessageQueryRequest;
import com.im.admin.dto.response.PageResponse;
import com.im.admin.service.AdminMessageService;
import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import com.im.core.dto.response.MessageResponse;
import com.im.core.entity.Message;
import com.im.core.entity.User;
import com.im.core.mapper.MessageMapper;
import com.im.core.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 管理后台消息服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminMessageServiceImpl implements AdminMessageService {

    private final MessageMapper messageMapper;
    private final UserMapper userMapper;

    @Override
    public PageResponse<MessageResponse> queryMessages(MessageQueryRequest request) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();

        // 会话过滤
        if (request.getConversationId() != null) {
            wrapper.eq(Message::getConversationId, request.getConversationId());
        }

        // 发送人过滤
        if (request.getSenderId() != null) {
            wrapper.eq(Message::getSenderId, request.getSenderId());
        }

        // 消息类型过滤
        if (request.getType() != null) {
            wrapper.eq(Message::getType, request.getType());
        }

        // 关键词搜索（消息内容）
        if (StringUtils.hasText(request.getKeyword())) {
            wrapper.like(Message::getContent, "%" + request.getKeyword() + "%");
        }

        // 时间范围
        if (request.getStartTime() != null) {
            wrapper.ge(Message::getSendTime, request.getStartTime());
        }
        if (request.getEndTime() != null) {
            wrapper.le(Message::getSendTime, request.getEndTime());
        }

        // 排序
        wrapper.orderByDesc(Message::getSendTime);

        // 分页查询
        Page<Message> page = new Page<>(request.getPage(), request.getSize());
        IPage<Message> result = messageMapper.selectPage(page, wrapper);

        List<MessageResponse> list = result.getRecords().stream()
                .map(this::toMessageResponse)
                .collect(Collectors.toList());

        return PageResponse.of(list, result.getTotal(), request.getPage(), request.getSize());
    }

    @Override
    public MessageResponse getMessageDetail(Long messageId) {
        Message message = messageMapper.selectById(messageId);
        if (message == null) {
            throw new BusinessException(ResultCode.MESSAGE_NOT_FOUND);
        }
        return toMessageResponse(message);
    }

    @Override
    @Transactional
    public void deleteMessage(Long messageId, String reason) {
        Message message = messageMapper.selectById(messageId);
        if (message == null) {
            throw new BusinessException(ResultCode.MESSAGE_NOT_FOUND);
        }

        // 逻辑删除
        messageMapper.deleteById(messageId);

        log.info("删除消息: messageId={}, reason={}", messageId, reason);
    }

    @Override
    @Transactional
    public void batchDeleteMessages(List<Long> messageIds, String reason) {
        if (messageIds == null || messageIds.isEmpty()) {
            return;
        }

        messageMapper.deleteBatchIds(messageIds);

        log.info("批量删除消息: messageIds={}, reason={}", messageIds, reason);
    }

    @Override
    public long countMessages() {
        return messageMapper.selectCount(null);
    }

    @Override
    public long countTodayMessages() {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(Message::getSendTime, todayStart);
        return messageMapper.selectCount(wrapper);
    }

    @Override
    public Map<String, Long> getMessageTypeDistribution() {
        Map<String, Long> distribution = new HashMap<>();

        // 文本消息
        LambdaQueryWrapper<Message> textWrapper = new LambdaQueryWrapper<>();
        textWrapper.eq(Message::getType, 1);
        distribution.put("text", messageMapper.selectCount(textWrapper));

        // 图片消息
        LambdaQueryWrapper<Message> imageWrapper = new LambdaQueryWrapper<>();
        imageWrapper.eq(Message::getType, 2);
        distribution.put("image", messageMapper.selectCount(imageWrapper));

        // 文件消息
        LambdaQueryWrapper<Message> fileWrapper = new LambdaQueryWrapper<>();
        fileWrapper.eq(Message::getType, 3);
        distribution.put("file", messageMapper.selectCount(fileWrapper));

        // 代码消息
        LambdaQueryWrapper<Message> codeWrapper = new LambdaQueryWrapper<>();
        codeWrapper.eq(Message::getType, 4);
        distribution.put("code", messageMapper.selectCount(codeWrapper));

        // 系统消息
        LambdaQueryWrapper<Message> systemWrapper = new LambdaQueryWrapper<>();
        systemWrapper.eq(Message::getType, 5);
        distribution.put("system", messageMapper.selectCount(systemWrapper));

        return distribution;
    }

    /**
     * 转换为消息响应
     */
    private MessageResponse toMessageResponse(Message message) {
        User sender = userMapper.selectById(message.getSenderId());

        return MessageResponse.builder()
                .id(message.getId())
                .conversationId(message.getConversationId())
                .senderId(message.getSenderId())
                .senderName(sender != null ? sender.getNickname() : null)
                .senderAvatar(sender != null ? sender.getAvatar() : null)
                .type(message.getType())
                .content(message.getContent())
                .replyToId(message.getReplyToId())
                .status(message.getStatus())
                .sendTime(message.getSendTime())
                .build();
    }
}
