package com.guofan.module.notification.dto;

import com.guofan.module.notification.entity.Notification;
import lombok.Data;

import java.util.List;

@Data
public class NotificationListVO {
    private Long unread;

    List<Notification> list;
}
