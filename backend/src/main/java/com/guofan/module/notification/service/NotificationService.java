package com.guofan.module.notification.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.guofan.common.Result;
import com.guofan.common.UserContext;
import com.guofan.module.notification.dto.NotificationListVO;
import com.guofan.module.notification.entity.Notification;
import com.guofan.module.notification.mapper.NotificationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {
    @Autowired
    private NotificationMapper notificationMapper;

    public Result getNotificationList() {
        List<Notification> notifications = notificationMapper.selectList(
                new QueryWrapper<Notification>()
                        .eq("user_id", UserContext.getUserId())
                        .orderByDesc("created_time")
        );
        Long unreadCount = notificationMapper.selectCount(new QueryWrapper<Notification>()
                .eq("user_id", UserContext.getUserId()).eq("is_read", 0));
        NotificationListVO notificationListVO = new NotificationListVO();
        notificationListVO.setUnread(unreadCount);
        notificationListVO.setList(notifications);
        return Result.success(notificationListVO);
    }

    public Result readAll() {
        notificationMapper.update(null, new UpdateWrapper<Notification>()
                .eq("user_id", UserContext.getUserId())
                .set("is_read", 1));
        return Result.success();
    }
}
