package com.edu.notification.mq;

import com.edu.notification.entity.Notification;
import com.edu.notification.mapper.NotificationMapper;
import com.edu.notification.websocket.NotificationWebSocket;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RocketMQMessageListener(topic = "edu-notification-topic", consumerGroup = "edu-notification-consumer")
@RequiredArgsConstructor
public class NotificationConsumer implements RocketMQListener<String> {

    private final NotificationMapper notificationMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void onMessage(String message) {
        try {
            Notification notification = objectMapper.readValue(message, Notification.class);
            notificationMapper.insert(notification);

            // 实时推送给在线用户
            if (notification.getUserId() != null) {
                NotificationWebSocket.sendToUser(notification.getUserId(), notification);
            } else {
                NotificationWebSocket.broadcast(notification);
            }

            log.info("通知已处理: {}", notification.getTitle());
        } catch (Exception e) {
            log.error("处理通知消息失败", e);
        }
    }
}
