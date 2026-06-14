package com.yb.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 智能筛查结果
 */
@TableName("screening_result")
@Data
@NoArgsConstructor
public class SmartScreeningEntity<T> implements Serializable {
    private static final long serialVersionUID = 1L;

@TableId(type = IdType.AUTO)
    private Long id;

    private String studentNo;
    private String studentName;
    private String department;
    private String className;
    private String gradeCheck;
    private String enrollmentCheck;
    private String disciplineCheck;
    private String overallResult;
    private Date screeningTime;

    @JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat
    private Date addTime;
}