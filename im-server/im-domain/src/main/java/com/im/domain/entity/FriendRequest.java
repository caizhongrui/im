package com.im.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.im.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 好友申请实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("im_friend_request")
public class FriendRequest extends BaseEntity {

    /**
     * 申请人ID
     */
    private Long fromUserId;

    /**
     * 被申请人ID
     */
    private Long toUserId;

    /**
     * 申请消息
     */
    private String message;

    /**
     * 状态
     */
    private String status;

    // 状态常量
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_ACCEPTED = "ACCEPTED";
    public static final String STATUS_REJECTED = "REJECTED";
}
