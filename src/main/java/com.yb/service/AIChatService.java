package com.yb.service;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;

public interface AIChatService {

    SseEmitter chatStream(String sessionId, Long userId, String userRole, String message);

    Map<String, Object> chat(String sessionId, Long userId, String userRole, String message);

    void clearSession(String sessionId);
}
