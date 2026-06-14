package com.yb.dto.export;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AcademicWarningExcelRow {

    @ExcelProperty("学号")
    private String studentNo;

    @ExcelProperty("姓名")
    private String studentName;

    @ExcelProperty("院系")
    private String department;

    @ExcelProperty("班级")
    private String className;

    @ExcelProperty("预警科目")
    private String subject;

    @ExcelProperty("成绩")
    private Double score;

    @ExcelProperty("预警线")
    private Double threshold;

    @ExcelProperty("说明")
    private String remark;
}
