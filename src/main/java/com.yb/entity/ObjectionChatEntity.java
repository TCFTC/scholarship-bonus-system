package com.yb.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 异议申诉聊天
 */
@TableName("objection_chat")
@Data
@NoArgsConstructor
public class ObjectionChatEntity<T> implements Serializable {
    private static final long serialVersionUID = 1L;

@TableId(type = IdType.AUTO)
    private Long id;

    private Long objectionId;
    private String senderName;
    private String senderRole;
    private String message;
    private Date sendTime;

    @JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat
    private Date addTime;
}