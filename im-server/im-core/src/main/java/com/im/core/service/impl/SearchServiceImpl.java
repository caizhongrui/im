package com.im.core.service.impl;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.*;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.HighlightField;
import co.elastic.clients.elasticsearch.indices.CreateIndexRequest;
import co.elastic.clients.elasticsearch.indices.ExistsRequest;
import com.im.core.config.ElasticsearchConfig;
import com.im.core.dto.request.SearchMessageRequest;
import com.im.core.dto.response.SearchResultResponse;
import com.im.core.dto.response.SearchResultResponse.MessageSearchResult;
import com.im.core.entity.Conversation;
import com.im.core.entity.Message;
import com.im.core.entity.User;
import com.im.core.mapper.ConversationMapper;
import com.im.core.mapper.UserMapper;
import com.im.core.search.MessageDocument;
import com.im.core.service.ConversationService;
import com.im.core.service.SearchService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.StringReader;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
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
    private final ConversationService conversationService;
    private final ConversationMapper conversationMapper;
    private final UserMapper userMapper;

    @PostConstruct
    public void init() {
        try {
            initIndex();
        } catch (Exception e) {
            log.warn("初始化ES索引失败，可能ES服务未启动: {}", e.getMessage());
        }
    }

    @Override
    public void indexMessage(Message message, String senderName) {
        try {
            MessageDocument doc = MessageDocument.fromMessage(message, senderName);

            esClient.index(i -> i
                    .index(esConfig.getMessageIndex())
                    .id(message.getId().toString())
                    .document(doc));

            log.debug("索引消息成功: messageId={}", message.getId());
        } catch (Exception e) {
            log.error("索引消息失败: messageId={}", message.getId(), e);
        }
    }

    @Override
    public void indexMessages(List<Message> messages, Map<Long, String> senderNames) {
        if (messages.isEmpty()) return;

        try {
            BulkRequest.Builder bulkBuilder = new BulkRequest.Builder();

            for (Message message : messages) {
                String senderName = senderNames.get(message.getSenderId());
                MessageDocument doc = MessageDocument.fromMessage(message, senderName);

                bulkBuilder.operations(op -> op
                        .index(idx -> idx
                                .index(esConfig.getMessageIndex())
                                .id(message.getId().toString())
                                .document(doc)));
            }

            BulkResponse response = esClient.bulk(bulkBuilder.build());

            if (response.errors()) {
                log.error("批量索引消息有错误");
            } else {
                log.info("批量索引消息成功: count={}", messages.size());
            }
        } catch (Exception e) {
            log.error("批量索引消息失败", e);
        }
    }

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

    @Override
    public void deleteMessageIndex(Long messageId) {
        try {
            esClient.delete(d -> d
                    .index(esConfig.getMessageIndex())
                    .id(messageId.toString()));
            log.debug("删除消息索引成功: messageId={}", messageId);
        } catch (Exception e) {
            log.error("删除消息索引失败: messageId={}", messageId, e);
        }
    }

    @Override
    public void updateMessageIndex(Message message) {
        try {
            esClient.update(u -> u
                            .index(esConfig.getMessageIndex())
                            .id(message.getId().toString())
                            .doc(Map.of(
                                    "content", message.getContent(),
                                    "type", message.getType()
                            )),
                    MessageDocument.class);
            log.debug("更新消息索引成功: messageId={}", message.getId());
        } catch (Exception e) {
            log.error("更新消息索引失败: messageId={}", message.getId(), e);
        }
    }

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
                          "type": { "type": "keyword" },
                          "content": {
                            "type": "text",
                            "analyzer": "ik_max_word",
                            "search_analyzer": "ik_smart"
                          },
                          "sendTime": { "type": "date" },
                          "createdAt": { "type": "date" }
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

    /**
     * 获取用户可访问的会话ID列表
     */
    private List<Long> getAccessibleConversationIds(Long userId) {
        // 简化实现：返回用户参与的所有会话ID
        return conversationService.getUserConversations(userId).stream()
                .map(c -> c.getId())
                .collect(Collectors.toList());
    }

    /**
     * 获取会话名称
     */
    private String getConversationName(Long conversationId, Long userId) {
        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null) return "未知会话";

        if (Conversation.TYPE_PRIVATE.equals(conversation.getType())) {
            // 私聊：返回对方用户名
            List<Long> memberIds = conversationService.getConversationMemberIds(conversationId);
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
