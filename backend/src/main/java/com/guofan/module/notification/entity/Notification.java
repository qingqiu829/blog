package com.guofan.module.notification.entity;

import lombok.Data;

import java.util.Date;

@Data
public class Notification {
    private Long id;
    private Long userId;
    private String content;
    private Integer isRead;
    private Date createdTime;
}
