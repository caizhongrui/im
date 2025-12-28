package com.im.domain.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.im.domain.entity.DeviceSession;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 设备会话Mapper
 */
@Mapper
public interface DeviceSessionMapper extends BaseMapper<DeviceSession> {

    /**
     * 根据用户ID和设备ID查询
     */
    @Select("SELECT * FROM im_device_session WHERE user_id = #{userId} AND device_id = #{deviceId}")
    DeviceSession findByUserAndDevice(@Param("userId") Long userId, @Param("deviceId") String deviceId);

    /**
     * 查询用户的所有设备会话
     */
    @Select("SELECT * FROM im_device_session WHERE user_id = #{userId} ORDER BY last_active_time DESC")
    List<DeviceSession> findByUserId(@Param("userId") Long userId);

    /**
     * 查询用户的在线设备
     */
    @Select("SELECT * FROM im_device_session WHERE user_id = #{userId} AND is_online = true")
    List<DeviceSession> findOnlineDevices(@Param("userId") Long userId);

    /**
     * 更新设备在线状态
     */
    @Update("UPDATE im_device_session SET is_online = #{isOnline}, " +
            "last_active_time = NOW(), updated_at = NOW() " +
            "WHERE user_id = #{userId} AND device_id = #{deviceId}")
    int updateOnlineStatus(@Param("userId") Long userId, @Param("deviceId") String deviceId,
                           @Param("isOnline") boolean isOnline);

    /**
     * 更新最后同步消息ID
     */
    @Update("UPDATE im_device_session SET last_sync_message_id = #{lastSyncMessageId}, " +
            "last_sync_time = NOW(), updated_at = NOW() " +
            "WHERE user_id = #{userId} AND device_id = #{deviceId}")
    int updateLastSyncMessageId(@Param("userId") Long userId, @Param("deviceId") String deviceId,
                                @Param("lastSyncMessageId") Long lastSyncMessageId);

    /**
     * 清除用户的所有设备会话
     */
    @Update("UPDATE im_device_session SET is_online = false, updated_at = NOW() WHERE user_id = #{userId}")
    int setAllOffline(@Param("userId") Long userId);
}
