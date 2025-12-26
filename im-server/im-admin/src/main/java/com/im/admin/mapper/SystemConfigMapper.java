package com.im.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.im.admin.entity.SystemConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 系统配置 Mapper
 */
@Mapper
public interface SystemConfigMapper extends BaseMapper<SystemConfig> {

    /**
     * 按分组查询配置
     */
    @Select("SELECT * FROM im_system_config WHERE config_group = #{group}")
    List<SystemConfig> selectByGroup(@Param("group") String group);

    /**
     * 按键查询配置
     */
    @Select("SELECT * FROM im_system_config WHERE config_key = #{key}")
    SystemConfig selectByKey(@Param("key") String key);
}
