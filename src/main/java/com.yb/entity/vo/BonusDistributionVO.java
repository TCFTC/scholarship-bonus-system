package com.yb.entity.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;

@Data
@NoArgsConstructor
public class BonusDistributionVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long applicationId;
    private String studentNo;
    private String studentName;
    private String bonusName;
    private Double bonusAmount;
    private String bankCardNo;
    private String bankName;
    private String cardHolderName;

    @JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd")
    @DateTimeFormat
    private Date distributeDate;

    private String status;

    @JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat
    private Date addTime;
}
