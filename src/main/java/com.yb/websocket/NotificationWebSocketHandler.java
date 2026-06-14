package com.yb.websocket;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import com.alibaba.fastjson.JSON;

public class NotificationWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(NotificationWebSocketHandler.class);

    private static final ConcurrentHashMap<String, WebSocketSession> sessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        String role = getQueryParam(session, "role");
        String userId = getQueryParam(session, "userId");
        String key;
        if (userId != null && !userId.isEmpty()) {
            key = (role != null ? role : "anonymous") + "_" + userId + "_" + session.getId();
        } else {
            key = (role != null ? role : "anonymous") + "_" + session.getId();
        }
        sessions.put(key, session);
        log.info("WebSocket connected: {}", key);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        // Client can send heartbeat or subscription messages
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.values().removeIf(s -> s.getId().equals(session.getId()));
        log.info("WebSocket disconnected: {}", session.getId());
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.error("WebSocket error: {}", exception.getMessage());
        sessions.values().removeIf(s -> s.getId().equals(session.getId()));
    }

    /**
     * 向指定角色推送消息（广播给该角色所有在线用户）
     */
    public static void sendToRole(String role, Object message) {
        String json = JSON.toJSONString(message);
        String prefix = role + "_";
        sessions.forEach((key, session) -> {
            if (key.startsWith(prefix) && session.isOpen()) {
                try {
                    session.sendMessage(new TextMessage(json));
                } catch (IOException e) {
                    log.error("Failed to send message to {}: {}", key, e.getMessage());
                }
            }
        });
    }

    /**
     * 向指定角色的特定用户推送消息
     */
    public static void sendToUser(String role, String userId, Object message) {
        String json = JSON.toJSONString(message);
        String prefix = role + "_" + userId + "_";
        sessions.forEach((key, session) -> {
            if (key.startsWith(prefix) && session.isOpen()) {
                try {
                    session.sendMessage(new TextMessage(json));
                } catch (IOException e) {
                    log.error("Failed to send message to {}: {}", key, e.getMessage());
                }
            }
        });
    }

    /**
     * 向所有连接推送消息
     */
    public static void broadcast(Object message) {
        String json = JSON.toJSONString(message);
        sessions.forEach((key, session) -> {
            if (session.isOpen()) {
                try {
                    session.sendMessage(new TextMessage(json));
                } catch (IOException e) {
                    log.error("Failed to broadcast to {}: {}", key, e.getMessage());
                }
            }
        });
    }

    /**
     * 推送审核通知
     */
    public static void notifyAudit(String role, String tableName, String auditStatus, int count) {
        Map<String, Object> msg = new ConcurrentHashMap<>();
        msg.put("type", "AUDIT");
        msg.put("table", tableName);
        msg.put("status", auditStatus);
        msg.put("count", count);
        msg.put("message", "表[" + tableName + "]批量审核完成，共" + count + "条记录，状态:" + auditStatus);
        msg.put("timestamp", System.currentTimeMillis());
        sendToRole(role, msg);
    }

    /**
     * 推送新增数据通知
     */
    public static void notifyNewRecord(String role, String tableName, String title) {
        Map<String, Object> msg = new ConcurrentHashMap<>();
        msg.put("type", "NEW_RECORD");
        msg.put("table", tableName);
        msg.put("title", title);
        msg.put("message", "新增了一条[" + tableName + "]记录: " + title);
        msg.put("timestamp", System.currentTimeMillis());
        sendToRole(role, msg);
    }

    public static int getConnectionCount() {
        return sessions.size();
    }

    private String getQueryParam(WebSocketSession session, String param) {
        if (session.getUri() != null && session.getUri().getQuery() != null) {
            String[] params = session.getUri().getQuery().split("&");
            for (String p : params) {
                String[] kv = p.split("=");
                if (kv.length == 2 && kv[0].equals(param)) {
                    return kv[1];
                }
            }
        }
        return null;
    }
}
