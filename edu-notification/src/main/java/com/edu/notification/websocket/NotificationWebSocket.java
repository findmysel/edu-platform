package com.edu.notification.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@ServerEndpoint("/ws/notification/{userId}")
public class NotificationWebSocket {

    private static final Map<Long, Session> USER_SESSIONS = new ConcurrentHashMap<>();
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private Long userId;

    @OnOpen
    public void onOpen(Session session, @PathParam("userId") Long userId) {
        this.userId = userId;
        USER_SESSIONS.put(userId, session);
        log.info("通知WebSocket连接建立 - 用户: {}", userId);
    }

    @OnClose
    public void onClose() {
        USER_SESSIONS.remove(userId);
        log.info("通知WebSocket连接关闭 - 用户: {}", userId);
    }

    @OnError
    public void onError(Session session, Throwable error) {
        log.error("通知WebSocket错误 - 用户: {}", userId, error);
    }

    public static void sendToUser(Long userId, Object message) {
        Session session = USER_SESSIONS.get(userId);
        if (session != null && session.isOpen()) {
            try {
                session.getBasicRemote().sendText(MAPPER.writeValueAsString(message));
            } catch (IOException e) {
                log.error("推送通知失败 - 用户: {}", userId, e);
            }
        }
    }

    public static void broadcast(Object message) {
        String msg;
        try {
            msg = MAPPER.writeValueAsString(message);
        } catch (Exception e) {
            log.error("序列化失败", e);
            return;
        }
        USER_SESSIONS.values().forEach(session -> {
            if (session.isOpen()) {
                try {
                    session.getBasicRemote().sendText(msg);
                } catch (IOException e) {
                    log.error("广播通知失败", e);
                }
            }
        });
    }
}
