package com.yb.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yb.entity.ChatMemoryEntity;
import java.util.List;

public interface ChatMemoryService extends IService<ChatMemoryEntity> {

    List<ChatMemoryEntity> getRecentBySession(String sessionId, int limit);

    void saveMessage(String sessionId, Long userId, String userRole, String role, String content);

    void saveToolCall(String sessionId, Long userId, String userRole, String toolName, String content);

    void deleteBySession(String sessionId);
}
