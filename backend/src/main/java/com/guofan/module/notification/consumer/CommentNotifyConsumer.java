package com.guofan.module.notification.consumer;

import com.guofan.module.comment.entity.CommentEvent;
import com.guofan.module.notification.entity.Notification;
import com.guofan.module.notification.mapper.NotificationMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

@Slf4j
@Component
@RocketMQMessageListener(
        topic = "comment-notify-topic",
        consumerGroup = "blog-notify-group"
)
public class CommentNotifyConsumer implements RocketMQListener<CommentEvent> {

    @Autowired
    private NotificationMapper notificationMapper;

    @Override
    public void onMessage(CommentEvent commentEvent) {
        Notification notification = new Notification();
        notification.setUserId(commentEvent.getAuthorId());
        notification.setContent("你的文章有新评论：" + commentEvent.getContent());
        notification.setIsRead(0);
        notification.setCreatedTime(new Date());

        log.info("通知插入中");
        notificationMapper.insert(notification);
        log.info("通知插入成功");
    }

}
