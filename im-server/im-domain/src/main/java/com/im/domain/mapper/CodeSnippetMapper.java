package com.im.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.im.domain.entity.CodeSnippet;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 代码片段 Mapper
 */
@Mapper
public interface CodeSnippetMapper extends BaseMapper<CodeSnippet> {

    /**
     * 根据消息ID查询代码片段
     */
    @Select("SELECT * FROM im_code_snippet WHERE message_id = #{messageId} AND deleted = 0")
    CodeSnippet findByMessageId(@Param("messageId") Long messageId);
}
