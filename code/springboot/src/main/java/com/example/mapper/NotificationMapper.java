package com.example.mapper;

import com.example.entity.Notification;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface NotificationMapper {

    void insert(Notification notification);

    void deleteById(Integer id);

    void updateById(Notification notification);

    Notification selectById(Integer id);

    List<Notification> selectAll(Notification notification);

    @Select("select * from notification where user_id = #{userId} order by create_time desc")
    List<Notification> selectByUserId(Integer userId);

    @Select("select count(*) from notification where user_id = #{userId} and is_read = 0")
    int countUnread(Integer userId);

    @Update("update notification set is_read = 1 where id = #{id}")
    void markAsRead(Integer id);

    @Update("update notification set is_read = 1 where user_id = #{userId}")
    void markAllAsRead(Integer userId);
}
