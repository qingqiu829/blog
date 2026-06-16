package com.guofan.module.notification.controller;

import com.guofan.common.Result;
import com.guofan.module.notification.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    @Autowired
    private NotificationService notificationService;

    @GetMapping
    private Result getNotificationList() {
        return notificationService.getNotificationList();
    }
    @PutMapping("/read-all")
    private Result readAll() {
        return notificationService.readAll();
    }
}
