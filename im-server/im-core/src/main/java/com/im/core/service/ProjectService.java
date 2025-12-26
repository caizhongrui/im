package com.im.core.service;

import com.im.core.dto.request.CreateProjectRequest;
import com.im.core.dto.response.GroupMemberResponse;
import com.im.core.dto.response.ProjectResponse;

import java.util.List;

/**
 * 项目服务接口
 */
public interface ProjectService {

    /**
     * 创建项目（自动创建关联群组）
     */
    ProjectResponse createProject(Long userId, CreateProjectRequest request);

    /**
     * 获取项目详情
     */
    ProjectResponse getProject(Long userId, Long projectId);

    /**
     * 获取用户参与的项目列表
     */
    List<ProjectResponse> getUserProjects(Long userId);

    /**
     * 更新项目信息
     */
    ProjectResponse updateProject(Long userId, Long projectId, String name, String description);

    /**
     * 归档项目
     */
    void archiveProject(Long userId, Long projectId);

    /**
     * 添加项目成员（自动同步到项目群组）
     */
    void addMembers(Long userId, Long projectId, List<Long> memberIds);

    /**
     * 移除项目成员（自动同步到项目群组）
     */
    void removeMember(Long userId, Long projectId, Long memberId);

    /**
     * 获取项目成员列表
     */
    List<GroupMemberResponse> getProjectMembers(Long userId, Long projectId);

    /**
     * 检查用户是否是项目成员
     */
    boolean isMember(Long userId, Long projectId);

    /**
     * 检查用户是否是项目管理员
     */
    boolean isAdmin(Long userId, Long projectId);
}
