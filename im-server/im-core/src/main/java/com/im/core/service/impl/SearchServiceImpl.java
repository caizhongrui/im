package com.im.core.service.impl;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch.core.*;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.HighlightField;
import co.elastic.clients.elasticsearch.indices.CreateIndexRequest;
import co.elastic.clients.elasticsearch.indices.ExistsRequest;
import com.im.core.config.ElasticsearchConfig;
import com.im.core.dto.request.SearchMessageRequest;
import com.im.core.dto.response.MessageReadResponse;
import com.im.core.dto.response.SearchResultResponse;
import com.im.core.dto.response.SearchResultResponse.MessageSearchResult;
import com.im.domain.entity.Conversation;
import com.im.domain.entity.User;
import com.im.domain.mapper.ConversationMapper;
import com.im.domain.mapper.ConversationMemberMapper;
import com.im.domain.mapper.UserMapper;
import com.im.core.search.MessageDocument;
import com.im.core.service.SearchService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.StringReader;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 搜索服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SearchServiceImpl implements SearchService {

    private final ElasticsearchClient esClient;
    private final ElasticsearchConfig esConfig;
    private final ConversationMapper conversationMapper;
    private final ConversationMemberMapper conversationMemberMapper;
    private final UserMapper userMapper;

    @PostConstruct
    public void init() {
        try {
            initIndex();
        } catch (Exception e) {
            log.warn("初始化ES索引失败，可能ES服务未启动: {}", e.getMessage());
        }
    }

    // ==================== 消息 CRUD ====================

    @Override
    public MessageDocument saveMessage(MessageDocument message) {
        try {
            esClient.index(i -> i
                    .index(esConfig.getMessageIndex())
                    .id(message.getId().toString())
                    .document(message));

            log.debug("保存消息成功: messageId={}", message.getId());
            return message;
        } catch (Exception e) {
            log.error("保存消息失败: messageId={}", message.getId(), e);
            throw new RuntimeException("保存消息失败", e);
        }
    }

    @Override
    public MessageDocument getMessageById(Long messageId) {
        try {
            GetResponse<MessageDocument> response = esClient.get(g -> g
                            .index(esConfig.getMessageIndex())
                            .id(messageId.toString()),
                    MessageDocument.class);

            if (response.found()) {
                return response.source();
            }
            return null;
        } catch (Exception e) {
            log.error("获取消息失败: messageId={}", messageId, e);
            return null;
        }
    }

    @Override
    public List<MessageDocument> getConversationMessages(Long conversationId, Long beforeMessageId, int limit) {
        try {
            BoolQuery.Builder boolQuery = new BoolQuery.Builder();
            boolQuery.filter(f -> f.term(t -> t
                    .field("conversationId")
                    .value(conversationId)));

            // 分页条件：获取比指定消息ID更早的消息
            if (beforeMessageId != null) {
                boolQuery.filter(f -> f.range(r -> r
                        .field("id")
                        .lt(co.elastic.clients.json.JsonData.of(beforeMessageId))));
            }

            SearchResponse<MessageDocument> response = esClient.search(s -> s
                            .index(esConfig.getMessageIndex())
                            .query(q -> q.bool(boolQuery.build()))
                            .sort(so -> so.field(f -> f.field("id").order(co.elastic.clients.elasticsearch._types.SortOrder.Desc)))
                            .size(Math.min(limit, 100)),
                    MessageDocument.class);

            List<MessageDocument> messages = new ArrayList<>();
            for (Hit<MessageDocument> hit : response.hits().hits()) {
                if (hit.source() != null) {
                    messages.add(hit.source());
                }
            }

            // 反转为时间正序（旧消息在前，新消息在后）
            java.util.Collections.reverse(messages);
            return messages;
        } catch (Exception e) {
            log.error("获取会话消息失败: conversationId={}", conversationId, e);
            return new ArrayList<>();
        }
    }

    @Override
    public void updateMessage(Long messageId, String content, String status) {
        try {
            Map<String, Object> updates = new HashMap<>();
            if (content != null) {
                updates.put("content", content);
            }
            if (status != null) {
                updates.put("status", status);
                // 撤回时同时更新消息类型
                if ("REVOKED".equals(status)) {
                    updates.put("type", "REVOKED");
                }
            }
            updates.put("updatedAt", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

            esClient.update(u -> u
                            .index(esConfig.getMessageIndex())
                            .id(messageId.toString())
                            .doc(updates),
                    MessageDocument.class);

            log.debug("更新消息成功: messageId={}", messageId);
        } catch (Exception e) {
            log.error("更新消息失败: messageId={}", messageId, e);
        }
    }

    @Override
    public void deleteMessage(Long messageId) {
        try {
            esClient.delete(d -> d
                    .index(esConfig.getMessageIndex())
                    .id(messageId.toString()));
            log.debug("删除消息成功: messageId={}", messageId);
        } catch (Exception e) {
            log.error("删除消息失败: messageId={}", messageId, e);
        }
    }

    // ==================== 已读状态 ====================

    @Override
    public void markAsRead(Long messageId, Long userId, String nickname, String avatar) {
        try {
            MessageDocument message = getMessageById(messageId);
            if (message == null) {
                log.warn("消息不存在，无法标记已读: messageId={}", messageId);
                return;
            }

            // 添加已读记录
            message.addReadRecord(userId, nickname, avatar);

            // 更新到 ES
            esClient.index(i -> i
                    .index(esConfig.getMessageIndex())
                    .id(messageId.toString())
                    .document(message));

            log.debug("标记消息已读成功: messageId={}, userId={}", messageId, userId);
        } catch (Exception e) {
            log.error("标记消息已读失败: messageId={}, userId={}", messageId, userId, e);
        }
    }

    @Override
    public void batchMarkAsRead(List<Long> messageIds, Long userId, String nickname, String avatar) {
        if (messageIds == null || messageIds.isEmpty()) return;

        for (Long messageId : messageIds) {
            markAsRead(messageId, userId, nickname, avatar);
        }
    }

    @Override
    public MessageReadResponse getReadStatus(Long messageId, int totalMembers) {
        try {
            MessageDocument message = getMessageById(messageId);
            if (message == null) {
                return MessageReadResponse.builder()
                        .messageId(messageId)
                        .readCount(0)
                        .totalCount(totalMembers)
                        .isRead(false)
                        .readUsers(new ArrayList<>())
                        .unreadUsers(new ArrayList<>())
                        .build();
            }

            List<MessageReadResponse.Reader> readUsers = new ArrayList<>();
            if (message.getReadBy() != null) {
                for (MessageDocument.ReadRecord record : message.getReadBy()) {
                    readUsers.add(MessageReadResponse.Reader.builder()
                            .userId(record.getUserId())
                            .nickname(record.getNickname())
                            .avatar(record.getAvatar())
                            .readTime(record.getReadTime())
                            .build());
                }
            }

            int readCount = message.getReadCount();
            return MessageReadResponse.builder()
                    .messageId(messageId)
                    .readCount(readCount)
                    .totalCount(totalMembers)
                    .isRead(readCount > 0)
                    .readUsers(readUsers)
                    .unreadUsers(new ArrayList<>()) // 由调用方填充
                    .build();
        } catch (Exception e) {
            log.error("获取消息已读状态失败: messageId={}", messageId, e);
            return MessageReadResponse.builder()
                    .messageId(messageId)
                    .readCount(0)
                    .totalCount(totalMembers)
                    .isRead(false)
                    .readUsers(new ArrayList<>())
                    .unreadUsers(new ArrayList<>())
                    .build();
        }
    }

    // ==================== 搜索功能 ====================

    @Override
    public SearchResultResponse searchMessages(Long userId, SearchMessageRequest request) {
        try {
            // 获取用户有权访问的会话ID列表
            List<Long> accessibleConversationIds = getAccessibleConversationIds(userId);
            if (accessibleConversationIds.isEmpty()) {
                return buildEmptyResult(request);
            }

            // 构建查询
            BoolQuery.Builder boolQuery = new BoolQuery.Builder();

            // 限制在用户有权访问的会话中搜索
            if (request.getConversationId() != null) {
                if (!accessibleConversationIds.contains(request.getConversationId())) {
                    return buildEmptyResult(request);
                }
                boolQuery.filter(f -> f.term(t -> t
                        .field("conversationId")
                        .value(request.getConversationId())));
            } else {
                boolQuery.filter(f -> f.terms(t -> t
                        .field("conversationId")
                        .terms(tv -> tv.value(accessibleConversationIds.stream()
                                .map(id -> co.elastic.clients.elasticsearch._types.FieldValue.of(id))
                                .collect(Collectors.toList())))));
            }

            // 关键词搜索
            if (request.getKeyword() != null && !request.getKeyword().isBlank()) {
                boolQuery.must(m -> m.match(mt -> mt
                        .field("content")
                        .query(request.getKeyword())));
            }

            // 发送者过滤
            if (request.getSenderId() != null) {
                boolQuery.filter(f -> f.term(t -> t
                        .field("senderId")
                        .value(request.getSenderId())));
            }

            // 消息类型过滤
            if (request.getMessageType() != null && !request.getMessageType().isBlank()) {
                boolQuery.filter(f -> f.term(t -> t
                        .field("type")
                        .value(request.getMessageType())));
            }

            // 时间范围过滤
            if (request.getStartTime() != null || request.getEndTime() != null) {
                boolQuery.filter(f -> f.range(r -> {
                    var range = r.field("sendTime");
                    if (request.getStartTime() != null) {
                        range.gte(co.elastic.clients.json.JsonData.of(
                                request.getStartTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)));
                    }
                    if (request.getEndTime() != null) {
                        range.lte(co.elastic.clients.json.JsonData.of(
                                request.getEndTime().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)));
                    }
                    return range;
                }));
            }

            // 执行搜索
            SearchResponse<MessageDocument> response = esClient.search(s -> s
                            .index(esConfig.getMessageIndex())
                            .query(q -> q.bool(boolQuery.build()))
                            .from(request.getPage() * request.getSize())
                            .size(request.getSize())
                            .sort(so -> so.field(f -> f.field("sendTime").order(co.elastic.clients.elasticsearch._types.SortOrder.Desc)))
                            .highlight(h -> h
                                    .fields("content", HighlightField.of(hf -> hf
                                            .preTags("<em>")
                                            .postTags("</em>")))),
                    MessageDocument.class);

            // 构建结果
            long total = response.hits().total() != null ? response.hits().total().value() : 0;
            List<MessageSearchResult> results = new ArrayList<>();

            for (Hit<MessageDocument> hit : response.hits().hits()) {
                MessageDocument doc = hit.source();
                if (doc == null) continue;

                String highlightContent = null;
                if (hit.highlight() != null && hit.highlight().containsKey("content")) {
                    highlightContent = String.join("...", hit.highlight().get("content"));
                }

                // 获取会话名称
                String conversationName = getConversationName(doc.getConversationId(), userId);

                // 获取发送者头像
                User sender = userMapper.selectById(doc.getSenderId());

                results.add(MessageSearchResult.builder()
                        .messageId(doc.getId())
                        .conversationId(doc.getConversationId())
                        .conversationName(conversationName)
                        .senderId(doc.getSenderId())
                        .senderName(doc.getSenderName())
                        .senderAvatar(sender != null ? sender.getAvatar() : null)
                        .type(doc.getType())
                        .content(doc.getContent())
                        .highlightContent(highlightContent)
                        .sendTime(doc.getSendTime())
                        .build());
            }

            return SearchResultResponse.builder()
                    .total(total)
                    .page(request.getPage())
                    .size(request.getSize())
                    .totalPages((int) Math.ceil((double) total / request.getSize()))
                    .results(results)
                    .build();

        } catch (Exception e) {
            log.error("搜索消息失败", e);
            return buildEmptyResult(request);
        }
    }

    // ==================== 索引管理 ====================

    @Override
    public void initIndex() {
        try {
            boolean exists = esClient.indices().exists(ExistsRequest.of(e -> e
                    .index(esConfig.getMessageIndex()))).value();

            if (!exists) {
                String mapping = """
                    {
                      "mappings": {
                        "properties": {
                          "id": { "type": "long" },
                          "conversationId": { "type": "long" },
                          "senderId": { "type": "long" },
                          "senderName": { "type": "keyword" },
                          "senderAvatar": { "type": "keyword" },
                          "type": { "type": "keyword" },
                          "content": {
                            "type": "text",
                            "analyzer": "ik_max_word",
                            "search_analyzer": "ik_smart"
                          },
                          "status": { "type": "keyword" },
                          "replyToId": { "type": "long" },
                          "atUserIds": { "type": "long" },
                          "readBy": {
                            "type": "nested",
                            "properties": {
                              "userId": { "type": "long" },
                              "nickname": { "type": "keyword" },
                              "avatar": { "type": "keyword" },
                              "readTime": { "type": "date" }
                            }
                          },
                          "sendTime": { "type": "date" },
                          "createdAt": { "type": "date" },
                          "updatedAt": { "type": "date" }
                        }
                      }
                    }
                    """;

                esClient.indices().create(CreateIndexRequest.of(c -> c
                        .index(esConfig.getMessageIndex())
                        .withJson(new StringReader(mapping))));

                log.info("创建ES索引成功: {}", esConfig.getMessageIndex());
            }
        } catch (Exception e) {
            log.error("初始化ES索引失败", e);
        }
    }

    @Override
    public void rebuildIndex() {
        // TODO: 实现全量索引重建
        log.info("开始重建索引...");
    }

    // ==================== 管理后台统计 ====================

    @Override
    public long countMessages() {
        try {
            SearchResponse<MessageDocument> response = esClient.search(s -> s
                            .index(esConfig.getMessageIndex())
                            .query(q -> q.matchAll(m -> m))
                            .size(0),
                    MessageDocument.class);
            return response.hits().total() != null ? response.hits().total().value() : 0;
        } catch (Exception e) {
            log.error("统计消息总数失败", e);
            return 0;
        }
    }

    @Override
    public long countMessagesByTimeRange(String startTime, String endTime) {
        try {
            BoolQuery.Builder boolQuery = new BoolQuery.Builder();

            if (startTime != null || endTime != null) {
                boolQuery.filter(f -> f.range(r -> {
                    var range = r.field("sendTime");
                    if (startTime != null) {
                        range.gte(co.elastic.clients.json.JsonData.of(startTime));
                    }
                    if (endTime != null) {
                        range.lt(co.elastic.clients.json.JsonData.of(endTime));
                    }
                    return range;
                }));
            }

            SearchResponse<MessageDocument> response = esClient.search(s -> s
                            .index(esConfig.getMessageIndex())
                            .query(q -> q.bool(boolQuery.build()))
                            .size(0),
                    MessageDocument.class);
            return response.hits().total() != null ? response.hits().total().value() : 0;
        } catch (Exception e) {
            log.error("统计时间范围内消息数失败", e);
            return 0;
        }
    }

    @Override
    public Map<String, Long> countMessagesByType() {
        Map<String, Long> result = new HashMap<>();
        String[] types = {"TEXT", "IMAGE", "FILE", "CODE", "SYSTEM", "FORWARD"};

        for (String type : types) {
            try {
                SearchResponse<MessageDocument> response = esClient.search(s -> s
                                .index(esConfig.getMessageIndex())
                                .query(q -> q.term(t -> t.field("type").value(type)))
                                .size(0),
                        MessageDocument.class);
                long count = response.hits().total() != null ? response.hits().total().value() : 0;
                result.put(type.toLowerCase(), count);
            } catch (Exception e) {
                log.error("统计消息类型 {} 数量失败", type, e);
                result.put(type.toLowerCase(), 0L);
            }
        }
        return result;
    }

    @Override
    public AdminMessageQueryResult queryMessagesForAdmin(
            Long conversationId, Long senderId, String type, String keyword,
            String startTime, String endTime, int page, int size) {
        try {
            BoolQuery.Builder boolQuery = new BoolQuery.Builder();

            // 会话过滤
            if (conversationId != null) {
                boolQuery.filter(f -> f.term(t -> t.field("conversationId").value(conversationId)));
            }

            // 发送者过滤
            if (senderId != null) {
                boolQuery.filter(f -> f.term(t -> t.field("senderId").value(senderId)));
            }

            // 消息类型过滤
            if (type != null && !type.isBlank()) {
                boolQuery.filter(f -> f.term(t -> t.field("type").value(type)));
            }

            // 关键词搜索
            if (keyword != null && !keyword.isBlank()) {
                boolQuery.must(m -> m.match(mt -> mt.field("content").query(keyword)));
            }

            // 时间范围过滤
            if (startTime != null || endTime != null) {
                boolQuery.filter(f -> f.range(r -> {
                    var range = r.field("sendTime");
                    if (startTime != null) {
                        range.gte(co.elastic.clients.json.JsonData.of(startTime));
                    }
                    if (endTime != null) {
                        range.lte(co.elastic.clients.json.JsonData.of(endTime));
                    }
                    return range;
                }));
            }

            SearchResponse<MessageDocument> response = esClient.search(s -> s
                            .index(esConfig.getMessageIndex())
                            .query(q -> q.bool(boolQuery.build()))
                            .from(page * size)
                            .size(size)
                            .sort(so -> so.field(f -> f.field("sendTime").order(co.elastic.clients.elasticsearch._types.SortOrder.Desc))),
                    MessageDocument.class);

            List<MessageDocument> messages = new ArrayList<>();
            for (Hit<MessageDocument> hit : response.hits().hits()) {
                if (hit.source() != null) {
                    messages.add(hit.source());
                }
            }

            long total = response.hits().total() != null ? response.hits().total().value() : 0;

            return AdminMessageQueryResult.builder()
                    .messages(messages)
                    .total(total)
                    .build();
        } catch (Exception e) {
            log.error("管理后台查询消息失败", e);
            return AdminMessageQueryResult.builder()
                    .messages(new ArrayList<>())
                    .total(0)
                    .build();
        }
    }

    @Override
    public void batchDeleteMessages(List<Long> messageIds) {
        if (messageIds == null || messageIds.isEmpty()) return;

        for (Long messageId : messageIds) {
            deleteMessage(messageId);
        }
        log.info("批量删除消息完成: count={}", messageIds.size());
    }

    /**
     * 获取用户可访问的会话ID列表
     */
    private List<Long> getAccessibleConversationIds(Long userId) {
        return conversationMemberMapper.findConversationIdsByUser(userId);
    }

    /**
     * 获取会话名称
     */
    private String getConversationName(Long conversationId, Long userId) {
        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null) return "未知会话";

        if (Conversation.TYPE_PRIVATE.equals(conversation.getType())) {
            // 私聊：返回对方用户名
            List<Long> memberIds = conversationMemberMapper.findMemberIdsByConversation(conversationId);
            Long otherUserId = memberIds.stream()
                    .filter(id -> !id.equals(userId))
                    .findFirst()
                    .orElse(null);
            if (otherUserId != null) {
                User otherUser = userMapper.selectById(otherUserId);
                return otherUser != null ? otherUser.getNickname() : "未知用户";
            }
        }

        return conversation.getName();
    }

    /**
     * 构建空结果
     */
    private SearchResultResponse buildEmptyResult(SearchMessageRequest request) {
        return SearchResultResponse.builder()
                .total(0)
                .page(request.getPage())
                .size(request.getSize())
                .totalPages(0)
                .results(new ArrayList<>())
                .build();
    }
}
