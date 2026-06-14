package com.yb.dto.export;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ScholarshipProjectExcelRow {

    @ExcelProperty("项目名称")
    private String businessName;

    @ExcelProperty("项目类别")
    private String projectCategory;

    @ExcelProperty("金额")
    private Double amount;

    @ExcelProperty("所需材料")
    private String requiredFile;

    @ExcelProperty("收藏数")
    private Integer storeupCount;

    @ExcelProperty("评论数")
    private Integer discussCount;

    @ExcelProperty("创建时间")
    private String addTime;
}
