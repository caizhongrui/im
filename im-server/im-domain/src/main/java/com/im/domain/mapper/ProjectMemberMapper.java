package com.im.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.im.domain.entity.ProjectMember;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 项目成员 Mapper
 */
@Mapper
public interface ProjectMemberMapper extends BaseMapper<ProjectMember> {

    /**
     * 查询项目成员ID列表
     */
    @Select("SELECT user_id FROM im_project_member WHERE project_id = #{projectId} AND deleted = 0")
    List<Long> findMemberIdsByProject(@Param("projectId") Long projectId);

    /**
     * 查询用户在项目中的成员信息
     */
    @Select("SELECT * FROM im_project_member WHERE project_id = #{projectId} AND user_id = #{userId} AND deleted = 0")
    ProjectMember findByProjectAndUser(@Param("projectId") Long projectId, @Param("userId") Long userId);
}
