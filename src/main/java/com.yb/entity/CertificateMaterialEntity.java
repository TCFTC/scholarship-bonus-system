package com.yb.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * AI证明材料智能审核
 */
@TableName("certificate_material")
@Data
@NoArgsConstructor
public class CertificateMaterialEntity<T> implements Serializable {
    private static final long serialVersionUID = 1L;

@TableId(type = IdType.AUTO)
    private Long id;

    private String studentNo;
    private String studentName;
    private String department;
    private String className;
    private String certificateType;
    private String imagePath;
    private String ocrText;
    private String ocrStatus;
    private String reviewStatus;
    private String reviewResult;
    private String missingMaterial;
    private String fraudRisk;
    private String formatError;
    private String consistencyCheck;
    private String authenticityCheck;
    private String reviewDetail;
    @JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat
    private Date reviewTime;

    @JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat
    private Date addTime;
}