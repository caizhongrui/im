package com.im.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.im.domain.entity.Friendship;
import com.im.domain.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 好友关系 Mapper
 */
@Mapper
public interface FriendshipMapper extends BaseMapper<Friendship> {

    /**
     * 获取用户的好友列表
     */
    @Select("SELECT u.* FROM im_user u " +
            "INNER JOIN im_friendship f ON u.id = f.friend_id " +
            "WHERE f.user_id = #{userId} AND f.status = 'ACCEPTED' AND f.deleted = 0 AND u.deleted = 0 " +
            "ORDER BY u.nickname")
    List<User> findFriends(@Param("userId") Long userId);

    /**
     * 查询好友关系
     */
    @Select("SELECT * FROM im_friendship " +
            "WHERE user_id = #{userId} AND friend_id = #{friendId} AND deleted = 0")
    Friendship findByUserIdAndFriendId(@Param("userId") Long userId, @Param("friendId") Long friendId);
}
