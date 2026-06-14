package com.yb.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@NoArgsConstructor
public class ApplicationMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long applicationId;
    private String studentName;
    private String studentNumber;
    private String applicationName;
    private Double amount;
    private String message;
    private Date sendTime = new Date();
    private String messageType;
    private String counselorEmail;
    private String studentEmail;

    private String type;
    private String content;
    private Date sendtime;

    public Date getSendtime() { return sendtime; }
    public void setSendtime(Date sendtime) { this.sendtime = sendtime; }
    private String result;

    public ApplicationMessage(Long applicationId, String studentName, String studentNumber,
                              String applicationName, Double amount, String message, String messageType) {
        this.applicationId = applicationId;
        this.studentName = studentName;
        this.studentNumber = studentNumber;
        this.applicationName = applicationName;
        this.amount = amount;
        this.message = message;
        this.sendTime = new Date();
        this.messageType = messageType;
    }
}
