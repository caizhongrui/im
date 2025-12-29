package com.im.openapi.service;

import com.im.core.dto.response.GroupMemberResponse;
import com.im.openapi.dto.response.OpenGroupResponse;

import java.util.List;

/**
 * 开放平台 - 群组服务接口
 */
public interface OpenGroupService {

    /**
     * 创建群组
     */
    OpenGroupResponse createGroup(String name, Long ownerId, List<Long> memberIds);

    /**
     * 获取群组详情
     */
    OpenGroupResponse getGroupById(Long groupId);

    /**
     * 搜索群组
     */
    List<OpenGroupResponse> searchGroups(String keyword, int page, int size);

    /**
     * 获取群组成员列表
     */
    List<GroupMemberResponse> getGroupMembers(Long groupId);

    /**
     * 解散群组
     */
    void dissolveGroup(Long groupId, String reason);

    /**
     * 转让群主
     */
    void transferOwner(Long groupId, Long newOwnerId);

    /**
     * 添加群成员
     */
    void addMember(Long groupId, Long userId);

    /**
     * 添加群成员（批量）
     */
    void addMembers(Long groupId, List<Long> userIds);

    /**
     * 移除群成员
     */
    void removeMember(Long groupId, Long memberId);
}
