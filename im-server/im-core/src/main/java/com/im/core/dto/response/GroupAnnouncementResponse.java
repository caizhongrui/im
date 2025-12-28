package com.im.core.dto.response;

import com.im.domain.entity.GroupAnnouncement;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 群公告响应
 */
@Data
@Builder
public class GroupAnnouncementResponse {

    private Long id;
    private Long groupId;
    private String content;
    private Long publisherId;
    private String publisherName;
    private String publisherAvatar;
    private Boolean isPinned;
    private LocalDateTime createdAt;

    /**
     * 从实体转换
     */
    public static GroupAnnouncementResponse fromEntity(GroupAnnouncement announcement) {
        return GroupAnnouncementResponse.builder()
                .id(announcement.getId())
                .groupId(announcement.getGroupId())
                .content(announcement.getContent())
                .publisherId(announcement.getPublisherId())
                .isPinned(announcement.getIsPinned())
                .createdAt(announcement.getCreatedAt())
                .build();
    }
}
