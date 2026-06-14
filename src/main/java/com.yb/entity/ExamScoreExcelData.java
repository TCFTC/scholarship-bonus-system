package com.yb.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ExamScoreExcelData {

    @ExcelProperty("学号")
    private String studentNo;

    @ExcelProperty("学生姓名")
    private String studentName;

    @ExcelProperty("院系")
    private String department;

    @ExcelProperty("班级")
    private String className;

    @ExcelProperty("成绩")
    private String score;

    @ExcelProperty("考试时间")
    private String examTime;

    @ExcelProperty("科目")
    private String subject;

    @ExcelProperty("备注")
    private String remark;
}
