package com.im.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.im.domain.entity.FriendRequest;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 好友申请 Mapper
 */
@Mapper
public interface FriendRequestMapper extends BaseMapper<FriendRequest> {

    /**
     * 获取待处理的好友申请
     */
    @Select("SELECT * FROM im_friend_request " +
            "WHERE to_user_id = #{userId} AND status = 'PENDING' AND deleted = 0 " +
            "ORDER BY created_at DESC")
    List<FriendRequest> findPendingRequests(@Param("userId") Long userId);

    /**
     * 查询是否已有待处理的申请
     */
    @Select("SELECT * FROM im_friend_request " +
            "WHERE from_user_id = #{fromUserId} AND to_user_id = #{toUserId} AND status = 'PENDING' AND deleted = 0")
    FriendRequest findPendingRequest(@Param("fromUserId") Long fromUserId, @Param("toUserId") Long toUserId);
}
