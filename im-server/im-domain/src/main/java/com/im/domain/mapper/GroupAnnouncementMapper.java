package com.im.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.im.domain.entity.GroupAnnouncement;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 群公告 Mapper
 */
@Mapper
public interface GroupAnnouncementMapper extends BaseMapper<GroupAnnouncement> {

    /**
     * 查询群组公告列表
     */
    @Select("SELECT * FROM im_group_announcement WHERE group_id = #{groupId} AND deleted = 0 " +
            "ORDER BY is_pinned DESC, created_at DESC")
    List<GroupAnnouncement> findByGroupId(@Param("groupId") Long groupId);

    /**
     * 查询群组置顶公告
     */
    @Select("SELECT * FROM im_group_announcement WHERE group_id = #{groupId} AND is_pinned = 1 AND deleted = 0 " +
            "ORDER BY created_at DESC LIMIT 1")
    GroupAnnouncement findPinnedByGroupId(@Param("groupId") Long groupId);
}
