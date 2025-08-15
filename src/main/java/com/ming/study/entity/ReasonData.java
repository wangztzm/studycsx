package com.ming.study.entity;

import com.alibaba.excel.annotation.ExcelProperty;

/**
 * 生产环境原因数据实体类
 */
public class ReasonData {
    
    @ExcelProperty(value = "退货原因编码", index = 0)
    private String reasonCode;
    
    @ExcelProperty(value = "退货原因", index = 1)
    private String reasonName;
    
    // Getters and Setters
    public String getReasonCode() {
        return reasonCode;
    }
    
    public void setReasonCode(String reasonCode) {
        this.reasonCode = reasonCode;
    }
    
    public String getReasonName() {
        return reasonName;
    }
    
    public void setReasonName(String reasonName) {
        this.reasonName = reasonName;
    }
}