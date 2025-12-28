package com.im.admin.service;

import com.im.admin.dto.request.GroupQueryRequest;
import com.im.admin.dto.response.AdminGroupResponse;
import com.im.admin.dto.response.PageResponse;
import com.im.core.dto.response.GroupMemberResponse;

import java.util.List;

/**
 * 管理后台群组服务接口
 */
public interface AdminGroupService {

    /**
     * 分页查询群组
     */
    PageResponse<AdminGroupResponse> queryGroups(GroupQueryRequest request);

    /**
     * 获取群组详情
     */
    AdminGroupResponse getGroupDetail(Long groupId);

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
     * 移除群成员
     */
    void removeMember(Long groupId, Long memberId);

    /**
     * 添加群成员
     */
    void addMember(Long groupId, Long userId);

    /**
     * 创建群组
     */
    AdminGroupResponse createGroup(String name, Long ownerId, List<Long> memberIds);

    /**
     * 获取群组总数
     */
    long countGroups();

    /**
     * 获取今日新建群组数
     */
    long countTodayNewGroups();
}
