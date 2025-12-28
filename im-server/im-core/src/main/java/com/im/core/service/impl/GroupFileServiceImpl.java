package com.im.core.service.impl;

import com.im.common.exception.BusinessException;
import com.im.common.result.ResultCode;
import com.im.core.dto.response.GroupFileResponse;
import com.im.domain.entity.ConversationMember;
import com.im.domain.entity.FileInfo;
import com.im.domain.entity.Group;
import com.im.domain.entity.GroupFile;
import com.im.domain.entity.User;
import com.im.domain.mapper.ConversationMemberMapper;
import com.im.domain.mapper.FileMapper;
import com.im.domain.mapper.GroupFileMapper;
import com.im.domain.mapper.GroupMapper;
import com.im.domain.mapper.UserMapper;
import com.im.core.service.FileService;
import com.im.core.service.GroupFileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 群组共享文件服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GroupFileServiceImpl implements GroupFileService {

    private final GroupFileMapper groupFileMapper;
    private final GroupMapper groupMapper;
    private final FileMapper fileMapper;
    private final FileService fileService;
    private final ConversationMemberMapper memberMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public GroupFileResponse uploadFile(Long userId, Long groupId, MultipartFile file, String description) {
        // 获取群组信息
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        // 检查用户是否是群成员
        checkMembership(userId, group.getConversationId());

        // 上传文件到存储
        var fileResponse = fileService.uploadFile(userId, file);

        // 创建群文件记录
        GroupFile groupFile = new GroupFile();
        groupFile.setGroupId(groupId);
        groupFile.setFileId(fileResponse.getId());
        groupFile.setUploaderId(userId);
        groupFile.setDescription(description);
        groupFile.setDownloadCount(0);
        groupFile.setCreatedAt(LocalDateTime.now());
        groupFile.setUpdatedAt(LocalDateTime.now());
        groupFileMapper.insert(groupFile);

        // 获取上传者信息
        User uploader = userMapper.selectById(userId);

        // 构建响应
        GroupFileResponse response = GroupFileResponse.fromEntity(
                groupFile,
                fileMapper.selectById(fileResponse.getId()),
                fileResponse.getUrl()
        );
        if (uploader != null) {
            response.setUploaderName(uploader.getNickname());
            response.setUploaderAvatar(uploader.getAvatar());
        }

        log.info("群文件上传成功: groupId={}, fileId={}, uploaderId={}", groupId, groupFile.getId(), userId);

        return response;
    }

    @Override
    public List<GroupFileResponse> getGroupFiles(Long userId, Long groupId) {
        // 获取群组信息
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        // 检查用户是否是群成员
        checkMembership(userId, group.getConversationId());

        // 获取群文件列表
        List<GroupFile> groupFiles = groupFileMapper.findAllByGroupId(groupId);

        return buildGroupFileResponses(groupFiles);
    }

    @Override
    public GroupFileResponse getGroupFile(Long userId, Long groupId, Long groupFileId) {
        // 获取群组信息
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        // 检查用户是否是群成员
        checkMembership(userId, group.getConversationId());

        // 获取群文件
        GroupFile groupFile = groupFileMapper.findByGroupIdAndId(groupId, groupFileId);
        if (groupFile == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文件不存在");
        }

        return buildGroupFileResponse(groupFile);
    }

    @Override
    public String getDownloadUrl(Long userId, Long groupId, Long groupFileId) {
        // 获取群组信息
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        // 检查用户是否是群成员
        checkMembership(userId, group.getConversationId());

        // 获取群文件
        GroupFile groupFile = groupFileMapper.findByGroupIdAndId(groupId, groupFileId);
        if (groupFile == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文件不存在");
        }

        // 增加下载计数
        groupFileMapper.incrementDownloadCount(groupFileId);

        // 获取下载URL
        return fileService.getDownloadUrl(groupFile.getFileId());
    }

    @Override
    @Transactional
    public void deleteFile(Long userId, Long groupId, Long groupFileId) {
        // 获取群组信息
        Group group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        // 获取群文件
        GroupFile groupFile = groupFileMapper.findByGroupIdAndId(groupId, groupFileId);
        if (groupFile == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文件不存在");
        }

        // 检查删除权限：上传者本人 或 群主/管理员
        checkDeletePermission(userId, group.getConversationId(), groupFile.getUploaderId());

        // 软删除群文件记录
        groupFile.setDeleted(true);
        groupFile.setUpdatedAt(LocalDateTime.now());
        groupFileMapper.updateById(groupFile);

        log.info("群文件删除成功: groupId={}, fileId={}, deletedBy={}", groupId, groupFileId, userId);
    }

    @Override
    public List<GroupFileResponse> getGroupFilesByConversationId(Long userId, Long conversationId) {
        // 根据会话ID获取群组
        Group group = groupMapper.findByConversationId(conversationId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        // 检查用户是否是群成员
        checkMembership(userId, conversationId);

        // 获取群文件列表
        List<GroupFile> groupFiles = groupFileMapper.findAllByGroupId(group.getId());

        return buildGroupFileResponses(groupFiles);
    }

    @Override
    @Transactional
    public GroupFileResponse uploadFileByConversationId(Long userId, Long conversationId, MultipartFile file, String description) {
        // 根据会话ID获取群组
        Group group = groupMapper.findByConversationId(conversationId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        return uploadFile(userId, group.getId(), file, description);
    }

    @Override
    @Transactional
    public void deleteFileByConversationId(Long userId, Long conversationId, Long groupFileId) {
        // 根据会话ID获取群组
        Group group = groupMapper.findByConversationId(conversationId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        deleteFile(userId, group.getId(), groupFileId);
    }

    @Override
    public String getDownloadUrlByConversationId(Long userId, Long conversationId, Long groupFileId) {
        // 根据会话ID获取群组
        Group group = groupMapper.findByConversationId(conversationId);
        if (group == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "群组不存在");
        }

        return getDownloadUrl(userId, group.getId(), groupFileId);
    }

    /**
     * 检查用户是否是群成员
     */
    private void checkMembership(Long userId, Long conversationId) {
        ConversationMember member = memberMapper.findByConversationAndUser(conversationId, userId);
        if (member == null) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该群组的成员");
        }
    }

    /**
     * 检查删除权限：上传者本人 或 群主/管理员
     */
    private void checkDeletePermission(Long userId, Long conversationId, Long uploaderId) {
        // 如果是上传者本人，允许删除
        if (userId.equals(uploaderId)) {
            return;
        }

        // 检查是否是群主或管理员
        ConversationMember member = memberMapper.findByConversationAndUser(conversationId, userId);
        if (member == null) {
            throw new BusinessException(ResultCode.FORBIDDEN, "您不是该群组的成员");
        }

        String role = member.getRole();
        if (!ConversationMember.ROLE_OWNER.equals(role) && !ConversationMember.ROLE_ADMIN.equals(role)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只有上传者、群主或管理员可以删除此文件");
        }
    }

    /**
     * 构建群文件响应列表
     */
    private List<GroupFileResponse> buildGroupFileResponses(List<GroupFile> groupFiles) {
        if (groupFiles.isEmpty()) {
            return List.of();
        }

        // 批量获取文件信息
        List<Long> fileIds = groupFiles.stream().map(GroupFile::getFileId).collect(Collectors.toList());
        List<FileInfo> fileInfos = fileMapper.selectBatchIds(fileIds);
        Map<Long, FileInfo> fileInfoMap = fileInfos.stream()
                .collect(Collectors.toMap(FileInfo::getId, f -> f));

        // 批量获取上传者信息
        List<Long> uploaderIds = groupFiles.stream().map(GroupFile::getUploaderId).distinct().collect(Collectors.toList());
        List<User> uploaders = userMapper.selectBatchIds(uploaderIds);
        Map<Long, User> uploaderMap = uploaders.stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        return groupFiles.stream().map(gf -> {
            FileInfo fileInfo = fileInfoMap.get(gf.getFileId());
            User uploader = uploaderMap.get(gf.getUploaderId());

            String fileUrl = fileInfo != null ? fileService.getDownloadUrl(gf.getFileId()) : null;
            GroupFileResponse response = GroupFileResponse.fromEntity(gf, fileInfo, fileUrl);

            if (uploader != null) {
                response.setUploaderName(uploader.getNickname());
                response.setUploaderAvatar(uploader.getAvatar());
            }

            return response;
        }).collect(Collectors.toList());
    }

    /**
     * 构建单个群文件响应
     */
    private GroupFileResponse buildGroupFileResponse(GroupFile groupFile) {
        FileInfo fileInfo = fileMapper.selectById(groupFile.getFileId());
        User uploader = userMapper.selectById(groupFile.getUploaderId());

        String fileUrl = fileInfo != null ? fileService.getDownloadUrl(groupFile.getFileId()) : null;
        GroupFileResponse response = GroupFileResponse.fromEntity(groupFile, fileInfo, fileUrl);

        if (uploader != null) {
            response.setUploaderName(uploader.getNickname());
            response.setUploaderAvatar(uploader.getAvatar());
        }

        return response;
    }
}
