package com.yb.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yb.dao.ChatMemoryDao;
import com.yb.entity.ChatMemoryEntity;
import com.yb.service.ChatMemoryService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("chatMemoryService")
public class ChatMemoryServiceImpl extends ServiceImpl<ChatMemoryDao, ChatMemoryEntity> implements ChatMemoryService {

    @Override
    public List<ChatMemoryEntity> getRecentBySession(String sessionId, int limit) {
        return baseMapper.getRecentBySession(sessionId, limit);
    }

    @Override
    public void saveMessage(String sessionId, Long userId, String userRole, String role, String content) {
        ChatMemoryEntity entity = new ChatMemoryEntity(sessionId, userId, userRole, role, content);
        baseMapper.insert(entity);
    }

    @Override
    public void saveToolCall(String sessionId, Long userId, String userRole, String toolName, String content) {
        ChatMemoryEntity entity = new ChatMemoryEntity(sessionId, userId, userRole, "tool", content, toolName);
        baseMapper.insert(entity);
    }

    @Override
    public void deleteBySession(String sessionId) {
        baseMapper.deleteBySession(sessionId);
    }
}
