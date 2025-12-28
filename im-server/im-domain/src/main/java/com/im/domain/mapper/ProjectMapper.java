package com.im.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.im.domain.entity.Project;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 项目 Mapper
 */
@Mapper
public interface ProjectMapper extends BaseMapper<Project> {

    /**
     * 查询用户参与的项目
     */
    @Select("SELECT p.* FROM im_project p " +
            "INNER JOIN im_project_member m ON p.id = m.project_id " +
            "WHERE m.user_id = #{userId} AND m.deleted = 0 AND p.deleted = 0 " +
            "ORDER BY p.created_at DESC")
    List<Project> findUserProjects(@Param("userId") Long userId);
}
