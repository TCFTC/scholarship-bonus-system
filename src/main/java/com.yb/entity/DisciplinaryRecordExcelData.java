package com.yb.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class DisciplinaryRecordExcelData {

    @ExcelProperty("学号")
    private String studentNo;

    @ExcelProperty("学生姓名")
    private String studentName;

    @ExcelProperty("院系")
    private String department;

    @ExcelProperty("班级")
    private String className;

    @ExcelProperty("违纪类型")
    private String violationType;

    @ExcelProperty("违纪描述")
    private String violationDescription;

    @ExcelProperty("违纪日期")
    private String violationDate;

    @ExcelProperty("状态")
    private String status;
}
