package com.im.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.im.domain.entity.FileInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 文件 Mapper
 */
@Mapper
public interface FileMapper extends BaseMapper<FileInfo> {

    /**
     * 根据MD5查找已上传的文件（秒传）
     */
    @Select("SELECT * FROM im_file WHERE md5 = #{md5} AND status = 'UPLOADED' AND deleted = 0 LIMIT 1")
    FileInfo findByMd5(@Param("md5") String md5);

    /**
     * 根据名称查找文件
     */
    @Select("SELECT * FROM im_file WHERE name = #{name} AND deleted = 0 LIMIT 1")
    FileInfo findByName(@Param("name") String name);
}
