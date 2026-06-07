package com.edu.interactive.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.websocket.*;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@Slf4j
@Component
@ServerEndpoint("/ws/chat/{roomId}/{userId}/{username}")
public class ChatWebSocket {

    private static final Map<Long, CopyOnWriteArraySet<ChatWebSocket>> ROOM_SESSIONS = new ConcurrentHashMap<>();
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private Session session;
    private Long roomId;
    private Long userId;
    private String username;

    @OnOpen
    public void onOpen(Session session,
                       @PathParam("roomId") Long roomId,
                       @PathParam("userId") Long userId,
                       @PathParam("username") String username) {
        this.session = session;
        this.roomId = roomId;
        this.userId = userId;
        this.username = username;

        ROOM_SESSIONS.computeIfAbsent(roomId, k -> new CopyOnWriteArraySet<>()).add(this);

        log.info("用户 {} 进入直播间 {}, 当前在线: {}", username, roomId, getOnlineCount(roomId));

        // 广播系统消息
        broadcastToRoom(roomId, buildSystemMessage(username + " 进入了直播间"));
    }

    @OnClose
    public void onClose() {
        CopyOnWriteArraySet<ChatWebSocket> sessions = ROOM_SESSIONS.get(roomId);
        if (sessions != null) {
            sessions.remove(this);
            if (sessions.isEmpty()) {
                ROOM_SESSIONS.remove(roomId);
            }
        }

        log.info("用户 {} 离开直播间 {}, 当前在线: {}", username, roomId, getOnlineCount(roomId));
        broadcastToRoom(roomId, buildSystemMessage(username + " 离开了直播间"));
    }

    @OnMessage
    public void onMessage(String message) {
        log.debug("收到消息 - 直播间: {}, 用户: {}, 内容: {}", roomId, username, message);

        ChatMsg msg = new ChatMsg();
        msg.setRoomId(roomId);
        msg.setUserId(userId);
        msg.setUsername(username);
        msg.setContent(message);
        msg.setType(0);
        msg.setTime(LocalDateTime.now().toString());

        try {
            broadcastToRoom(roomId, MAPPER.writeValueAsString(msg));
        } catch (Exception e) {
            log.error("消息序列化失败", e);
        }
    }

    @OnError
    public void onError(Session session, Throwable error) {
        log.error("WebSocket错误 - 用户: {}, 直播间: {}", username, roomId, error);
    }

    private void broadcastToRoom(Long roomId, String message) {
        CopyOnWriteArraySet<ChatWebSocket> sessions = ROOM_SESSIONS.get(roomId);
        if (sessions != null) {
            sessions.forEach(ws -> {
                try {
                    ws.session.getBasicRemote().sendText(message);
                } catch (IOException e) {
                    log.error("发送消息失败", e);
                }
            });
        }
    }

    private String buildSystemMessage(String content) {
        try {
            ChatMsg msg = new ChatMsg();
            msg.setRoomId(roomId);
            msg.setUserId(0L);
            msg.setUsername("系统");
            msg.setContent(content);
            msg.setType(3);
            msg.setTime(LocalDateTime.now().toString());
            return MAPPER.writeValueAsString(msg);
        } catch (Exception e) {
            return "{\"type\":3,\"content\":\"" + content + "\"}";
        }
    }

    public static int getOnlineCount(Long roomId) {
        CopyOnWriteArraySet<ChatWebSocket> sessions = ROOM_SESSIONS.get(roomId);
        return sessions != null ? sessions.size() : 0;
    }

    @Data
    public static class ChatMsg {
        private Long roomId;
        private Long userId;
        private String username;
        private String content;
        private Integer type;
        private String time;
    }
}
