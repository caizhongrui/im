package com.im.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.im.domain.entity.GroupFile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 群组共享文件 Mapper
 */
@Mapper
public interface GroupFileMapper extends BaseMapper<GroupFile> {

    /**
     * 根据群组ID查询文件列表（分页）
     */
    @Select("SELECT * FROM im_group_file WHERE group_id = #{groupId} AND deleted = 0 ORDER BY created_at DESC")
    IPage<GroupFile> findByGroupId(Page<GroupFile> page, @Param("groupId") Long groupId);

    /**
     * 根据群组ID查询所有文件
     */
    @Select("SELECT * FROM im_group_file WHERE group_id = #{groupId} AND deleted = 0 ORDER BY created_at DESC")
    List<GroupFile> findAllByGroupId(@Param("groupId") Long groupId);

    /**
     * 根据群组ID和文件ID查询
     */
    @Select("SELECT * FROM im_group_file WHERE group_id = #{groupId} AND id = #{fileId} AND deleted = 0")
    GroupFile findByGroupIdAndId(@Param("groupId") Long groupId, @Param("fileId") Long fileId);

    /**
     * 增加下载次数
     */
    @Update("UPDATE im_group_file SET download_count = download_count + 1 WHERE id = #{id}")
    int incrementDownloadCount(@Param("id") Long id);

    /**
     * 统计群组文件数量
     */
    @Select("SELECT COUNT(*) FROM im_group_file WHERE group_id = #{groupId} AND deleted = 0")
    int countByGroupId(@Param("groupId") Long groupId);
}
