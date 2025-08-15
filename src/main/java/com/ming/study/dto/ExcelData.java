package com.ming.study.dto;

import com.alibaba.excel.annotation.ExcelProperty;

public class ExcelData {
    @ExcelProperty(value = "责任环节",index = 0)
    private String nodeName;

    @ExcelProperty(value = "W0A3",index = 1)
    private String W0A3;

    @ExcelProperty(value = "W0A3名称",index = 1)
    private String W0A3Name;
}
