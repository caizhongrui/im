package com.im.core.controller;

import com.im.common.result.Result;
import com.im.core.dto.request.CreateProjectRequest;
import com.im.core.dto.response.GroupMemberResponse;
import com.im.core.dto.response.ProjectResponse;
import com.im.core.security.UserPrincipal;
import com.im.core.service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 项目控制器
 */
@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    /**
     * 创建项目
     */
    @PostMapping
    public Result<ProjectResponse> createProject(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateProjectRequest request) {
        ProjectResponse response = projectService.createProject(principal.getId(), request);
        return Result.success(response);
    }

    /**
     * 获取项目详情
     */
    @GetMapping("/{projectId}")
    public Result<ProjectResponse> getProject(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long projectId) {
        ProjectResponse response = projectService.getProject(principal.getId(), projectId);
        return Result.success(response);
    }

    /**
     * 获取我的项目列表
     */
    @GetMapping
    public Result<List<ProjectResponse>> getUserProjects(
            @AuthenticationPrincipal UserPrincipal principal) {
        List<ProjectResponse> projects = projectService.getUserProjects(principal.getId());
        return Result.success(projects);
    }

    /**
     * 更新项目信息
     */
    @PutMapping("/{projectId}")
    public Result<ProjectResponse> updateProject(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long projectId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String description) {
        ProjectResponse response = projectService.updateProject(principal.getId(), projectId, name, description);
        return Result.success(response);
    }

    /**
     * 归档项目
     */
    @PostMapping("/{projectId}/archive")
    public Result<Void> archiveProject(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long projectId) {
        projectService.archiveProject(principal.getId(), projectId);
        return Result.success();
    }

    /**
     * 添加项目成员
     */
    @PostMapping("/{projectId}/members")
    public Result<Void> addMembers(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long projectId,
            @RequestBody List<Long> memberIds) {
        projectService.addMembers(principal.getId(), projectId, memberIds);
        return Result.success();
    }

    /**
     * 移除项目成员
     */
    @DeleteMapping("/{projectId}/members/{memberId}")
    public Result<Void> removeMember(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long projectId,
            @PathVariable Long memberId) {
        projectService.removeMember(principal.getId(), projectId, memberId);
        return Result.success();
    }

    /**
     * 获取项目成员列表
     */
    @GetMapping("/{projectId}/members")
    public Result<List<GroupMemberResponse>> getProjectMembers(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long projectId) {
        List<GroupMemberResponse> members = projectService.getProjectMembers(principal.getId(), projectId);
        return Result.success(members);
    }
}
