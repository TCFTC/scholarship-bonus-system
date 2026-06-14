package com.yb.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yb.entity.ChatMemoryEntity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

public interface ChatMemoryDao extends BaseMapper<ChatMemoryEntity> {

    @Select("""
            SELECT * FROM (
                SELECT * FROM chat_memory
                WHERE session_id = #{sessionId}
                ORDER BY created_at DESC
                LIMIT #{limit}
            ) recent ORDER BY created_at ASC
            """)
    List<ChatMemoryEntity> getRecentBySession(@Param("sessionId") String sessionId, @Param("limit") int limit);

    @Select("DELETE FROM chat_memory WHERE session_id = #{sessionId}")
    void deleteBySession(@Param("sessionId") String sessionId);
}
