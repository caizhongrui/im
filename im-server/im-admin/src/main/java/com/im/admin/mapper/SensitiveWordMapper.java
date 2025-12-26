package com.im.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.im.admin.entity.SensitiveWord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 敏感词 Mapper
 */
@Mapper
public interface SensitiveWordMapper extends BaseMapper<SensitiveWord> {

    /**
     * 查询所有启用的敏感词
     */
    @Select("SELECT * FROM im_sensitive_word WHERE enabled = 1 AND deleted = 0")
    List<SensitiveWord> selectAllEnabled();
}
