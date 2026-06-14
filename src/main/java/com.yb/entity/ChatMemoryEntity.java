package com.yb.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.Date;

@TableName("chat_memory")
@Data
@NoArgsConstructor
public class ChatMemoryEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String sessionId;
    private Long userId;
    private String userRole;
    private String role;
    private String content;
    private String toolName;

    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;

    public ChatMemoryEntity(String sessionId, Long userId, String userRole, String role, String content) {
        this.sessionId = sessionId;
        this.userId = userId;
        this.userRole = userRole;
        this.role = role;
        this.content = content;
    }

    public ChatMemoryEntity(String sessionId, Long userId, String userRole, String role, String content, String toolName) {
        this(sessionId, userId, userRole, role, content);
        this.toolName = toolName;
    }
}
