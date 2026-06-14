package com.yb.dto.export;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ApplicationInfoExcelRow {

    @ExcelProperty("申请名称")
    private String businessName;

    @ExcelProperty("申请类别")
    private String applicationCategory;

    @ExcelProperty("金额")
    private Double totalAmount;

    @ExcelProperty("学号")
    private String studentNo;

    @ExcelProperty("学生姓名")
    private String studentName;

    @ExcelProperty("院系")
    private String department;

    @ExcelProperty("班级")
    private String className;

    @ExcelProperty("申请时间")
    private String applicationTime;

    @ExcelProperty("审核状态")
    private String auditStatus;

    @ExcelProperty("审核回复")
    private String auditReply;

    @ExcelProperty("学生邮箱")
    private String studentEmail;
}
