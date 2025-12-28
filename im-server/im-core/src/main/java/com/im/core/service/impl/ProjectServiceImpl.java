package com.im.core.service.impl;

import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import com.im.core.dto.request.CreateProjectRequest;
import com.im.core.dto.response.GroupMemberResponse;
import com.im.core.dto.response.GroupResponse;
import com.im.core.dto.response.ProjectResponse;
import com.im.domain.entity.*;
import com.im.domain.mapper.*;
import com.im.core.service.ProjectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 项目服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private final ProjectMapper projectMapper;
    private final ProjectMemberMapper projectMemberMapper;
    private final GroupMapper groupMapper;
    private final ConversationMapper conversationMapper;
    private final ConversationMemberMapper conversationMemberMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public ProjectResponse createProject(Long userId, CreateProjectRequest request) {
        // 创建项目
        Project project = new Project();
        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setStatus(Project.STATUS_ACTIVE);
        project.setCreatorId(userId);
        project.setCreatedAt(LocalDateTime.now());
        project.setUpdatedAt(LocalDateTime.now());
        projectMapper.insert(project);

        // 添加创建者为项目负责人
        addProjectMember(project.getId(), userId, ProjectMember.ROLE_OWNER);

        // 添加其他成员
        if (request.getMemberIds() != null) {
            for (Long memberId : request.getMemberIds()) {
                if (!memberId.equals(userId)) {
                    addProjectMember(project.getId(), memberId, ProjectMember.ROLE_MEMBER);
                }
            }
        }

        Group group = null;
        // 自动创建项目群组
        if (request.getCreateGroup() == null || request.getCreateGroup()) {
            group = createProjectGroup(project, userId, request.getMemberIds());
        }

        // 构建响应
        ProjectResponse response = ProjectResponse.fromEntity(project);
        User creator = userMapper.selectById(userId);
        response.setCreatorName(creator != null ? creator.getNickname() : null);
        response.setMemberCount(1 + (request.getMemberIds() != null ? request.getMemberIds().size() : 0));
        if (group != null) {
            response.setGroupId(group.getId());
            response.setConversationId(group.getConversationId());
        }

        log.info("项目创建成功: projectId={}, name={}", project.getId(), project.getName());
        return response;
    }

    @Override
    public ProjectResponse getProject(Long userId, Long projectId) {
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "项目不存在");
        }

        // 检查是否是项目成员
        if (!isMember(userId, projectId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该项目的成员");
        }

        return buildProjectResponse(project);
    }

    @Override
    public List<ProjectResponse> getUserProjects(Long userId) {
        List<Project> projects = projectMapper.findUserProjects(userId);
        return projects.stream()
                .map(this::buildProjectResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ProjectResponse updateProject(Long userId, Long projectId, String name, String description) {
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "项目不存在");
        }

        if (!isAdmin(userId, projectId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只有项目管理员可以修改项目信息");
        }

        if (name != null && !name.isBlank()) {
            project.setName(name);
        }
        if (description != null) {
            project.setDescription(description);
        }
        project.setUpdatedAt(LocalDateTime.now());
        projectMapper.updateById(project);

        // 同步更新关联群组名称
        Group group = groupMapper.findByProjectId(projectId);
        if (group != null && name != null && !name.isBlank()) {
            group.setName(name + " 项目群");
            group.setUpdatedAt(LocalDateTime.now());
            groupMapper.updateById(group);

            // 同步更新会话名称
            Conversation conversation = conversationMapper.selectById(group.getConversationId());
            if (conversation != null) {
                conversation.setName(group.getName());
                conversation.setUpdatedAt(LocalDateTime.now());
                conversationMapper.updateById(conversation);
            }
        }

        return buildProjectResponse(project);
    }

    @Override
    @Transactional
    public void archiveProject(Long userId, Long projectId) {
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "项目不存在");
        }

        ProjectMember member = projectMemberMapper.findByProjectAndUser(projectId, userId);
        if (member == null || !ProjectMember.ROLE_OWNER.equals(member.getRole())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只有项目负责人可以归档项目");
        }

        project.setStatus(Project.STATUS_ARCHIVED);
        project.setUpdatedAt(LocalDateTime.now());
        projectMapper.updateById(project);

        log.info("项目归档成功: projectId={}", projectId);
    }

    @Override
    @Transactional
    public void addMembers(Long userId, Long projectId, List<Long> memberIds) {
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "项目不存在");
        }

        if (!isAdmin(userId, projectId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只有项目管理员可以添加成员");
        }

        List<Long> existingMemberIds = projectMemberMapper.findMemberIdsByProject(projectId);

        for (Long memberId : memberIds) {
            if (!existingMemberIds.contains(memberId)) {
                addProjectMember(projectId, memberId, ProjectMember.ROLE_MEMBER);
            }
        }

        // 同步到项目群组
        Group group = groupMapper.findByProjectId(projectId);
        if (group != null) {
            List<Long> groupMemberIds = conversationMemberMapper.findMemberIdsByConversation(group.getConversationId());
            for (Long memberId : memberIds) {
                if (!groupMemberIds.contains(memberId)) {
                    addConversationMember(group.getConversationId(), memberId, ConversationMember.ROLE_MEMBER);
                }
            }
        }

        log.info("添加项目成员成功: projectId={}, memberIds={}", projectId, memberIds);
    }

    @Override
    @Transactional
    public void removeMember(Long userId, Long projectId, Long memberId) {
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "项目不存在");
        }

        // 不能移除项目负责人
        ProjectMember memberToRemove = projectMemberMapper.findByProjectAndUser(projectId, memberId);
        if (memberToRemove == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "该用户不是项目成员");
        }
        if (ProjectMember.ROLE_OWNER.equals(memberToRemove.getRole())) {
            throw new BusinessException(ResultCode.OPERATION_NOT_ALLOWED, "不能移除项目负责人");
        }

        if (!isAdmin(userId, projectId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只有项目管理员可以移除成员");
        }

        // 软删除项目成员
        memberToRemove.setDeleted(true);
        memberToRemove.setUpdatedAt(LocalDateTime.now());
        projectMemberMapper.updateById(memberToRemove);

        // 同步从项目群组移除
        Group group = groupMapper.findByProjectId(projectId);
        if (group != null) {
            ConversationMember groupMember = conversationMemberMapper.findByConversationAndUser(
                    group.getConversationId(), memberId);
            if (groupMember != null) {
                groupMember.setDeleted(true);
                groupMember.setUpdatedAt(LocalDateTime.now());
                conversationMemberMapper.updateById(groupMember);
            }
        }

        log.info("移除项目成员成功: projectId={}, memberId={}", projectId, memberId);
    }

    @Override
    public List<GroupMemberResponse> getProjectMembers(Long userId, Long projectId) {
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "项目不存在");
        }

        if (!isMember(userId, projectId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该项目的成员");
        }

        List<Long> memberIds = projectMemberMapper.findMemberIdsByProject(projectId);
        if (memberIds.isEmpty()) {
            return new ArrayList<>();
        }

        List<User> users = userMapper.selectBatchIds(memberIds);
        Map<Long, User> userMap = users.stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        List<GroupMemberResponse> result = new ArrayList<>();
        for (Long memberId : memberIds) {
            ProjectMember member = projectMemberMapper.findByProjectAndUser(projectId, memberId);
            User user = userMap.get(memberId);
            if (member != null && user != null) {
                result.add(GroupMemberResponse.builder()
                        .userId(user.getId())
                        .nickname(user.getNickname())
                        .avatar(user.getAvatar())
                        .role(member.getRole())
                        .joinTime(member.getJoinedAt())
                        .build());
            }
        }

        // 按角色排序
        result.sort((a, b) -> getRoleWeight(b.getRole()) - getRoleWeight(a.getRole()));
        return result;
    }

    @Override
    public boolean isMember(Long userId, Long projectId) {
        ProjectMember member = projectMemberMapper.findByProjectAndUser(projectId, userId);
        return member != null;
    }

    @Override
    public boolean isAdmin(Long userId, Long projectId) {
        ProjectMember member = projectMemberMapper.findByProjectAndUser(projectId, userId);
        return member != null &&
                (ProjectMember.ROLE_OWNER.equals(member.getRole()) ||
                        ProjectMember.ROLE_ADMIN.equals(member.getRole()));
    }

    /**
     * 创建项目关联群组
     */
    private Group createProjectGroup(Project project, Long userId, List<Long> memberIds) {
        // 创建会话
        Conversation conversation = new Conversation();
        conversation.setType(Conversation.TYPE_PROJECT);
        conversation.setName(project.getName() + " 项目群");
        conversation.setOwnerId(userId);
        conversation.setCreatedAt(LocalDateTime.now());
        conversation.setUpdatedAt(LocalDateTime.now());
        conversationMapper.insert(conversation);

        // 创建群组
        Group group = new Group();
        group.setName(project.getName() + " 项目群");
        group.setDescription("项目 " + project.getName() + " 的自动关联群组");
        group.setOwnerId(userId);
        group.setType(Group.TYPE_PROJECT);
        group.setMaxMembers(500);
        group.setProjectId(project.getId());
        group.setConversationId(conversation.getId());
        group.setCreatedAt(LocalDateTime.now());
        group.setUpdatedAt(LocalDateTime.now());
        groupMapper.insert(group);

        // 添加创建者
        addConversationMember(conversation.getId(), userId, ConversationMember.ROLE_OWNER);

        // 添加其他成员
        if (memberIds != null) {
            for (Long memberId : memberIds) {
                if (!memberId.equals(userId)) {
                    addConversationMember(conversation.getId(), memberId, ConversationMember.ROLE_MEMBER);
                }
            }
        }

        log.info("项目群组创建成功: groupId={}, projectId={}", group.getId(), project.getId());
        return group;
    }

    /**
     * 添加项目成员
     */
    private void addProjectMember(Long projectId, Long userId, String role) {
        ProjectMember member = new ProjectMember();
        member.setProjectId(projectId);
        member.setUserId(userId);
        member.setRole(role);
        member.setJoinedAt(LocalDateTime.now());
        member.setCreatedAt(LocalDateTime.now());
        member.setUpdatedAt(LocalDateTime.now());
        projectMemberMapper.insert(member);
    }

    /**
     * 添加会话成员
     */
    private void addConversationMember(Long conversationId, Long userId, String role) {
        ConversationMember member = new ConversationMember();
        member.setConversationId(conversationId);
        member.setUserId(userId);
        member.setRole(role);
        member.setJoinTime(LocalDateTime.now());
        member.setUnreadCount(0);
        member.setIsPinned(false);
        member.setIsMuted(false);
        member.setCreatedAt(LocalDateTime.now());
        member.setUpdatedAt(LocalDateTime.now());
        conversationMemberMapper.insert(member);
    }

    /**
     * 构建项目响应
     */
    private ProjectResponse buildProjectResponse(Project project) {
        ProjectResponse response = ProjectResponse.fromEntity(project);

        // 获取创建者信息
        User creator = userMapper.selectById(project.getCreatorId());
        response.setCreatorName(creator != null ? creator.getNickname() : null);

        // 获取成员数量
        List<Long> memberIds = projectMemberMapper.findMemberIdsByProject(project.getId());
        response.setMemberCount(memberIds.size());

        // 获取关联群组
        Group group = groupMapper.findByProjectId(project.getId());
        if (group != null) {
            response.setGroupId(group.getId());
            response.setConversationId(group.getConversationId());
        }

        return response;
    }

    /**
     * 获取角色权重
     */
    private int getRoleWeight(String role) {
        if (ProjectMember.ROLE_OWNER.equals(role)) return 3;
        if (ProjectMember.ROLE_ADMIN.equals(role)) return 2;
        return 1;
    }
}
