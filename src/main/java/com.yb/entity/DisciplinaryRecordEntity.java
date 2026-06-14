package com.yb.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 违纪记录
 */
@TableName("disciplinary_record")
@Data
@NoArgsConstructor
public class DisciplinaryRecordEntity<T> implements Serializable {
    private static final long serialVersionUID = 1L;

@TableId(type = IdType.AUTO)
    private Long id;

    private String studentNo;
    private String studentName;
    private String department;
    private String className;
    private String violationType;
    private String violationDescription;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date violationDate;
    private String status;

    @JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat
    private Date addTime;
}