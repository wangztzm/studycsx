package com.ming.study.entity;

import com.alibaba.excel.annotation.ExcelProperty;

/**
 * 生产环境部门数据实体类
 */
public class DepartmentData {
    
    @ExcelProperty(value = "一级部门编码", index = 0)
    private String firstLevelDepartmentCode;
    
    @ExcelProperty(value = "一级部门名称", index = 1)
    private String firstLevelDepartmentName;
    
    @ExcelProperty(value = "二级部门编码", index = 2)
    private String secondLevelDepartmentCode;
    
    @ExcelProperty(value = "二级部门名称", index = 3)
    private String secondLevelDepartmentName;
    
    // Getters and Setters
    public String getFirstLevelDepartmentCode() {
        return firstLevelDepartmentCode;
    }
    
    public void setFirstLevelDepartmentCode(String firstLevelDepartmentCode) {
        this.firstLevelDepartmentCode = firstLevelDepartmentCode;
    }
    
    public String getFirstLevelDepartmentName() {
        return firstLevelDepartmentName;
    }
    
    public void setFirstLevelDepartmentName(String firstLevelDepartmentName) {
        this.firstLevelDepartmentName = firstLevelDepartmentName;
    }
    
    public String getSecondLevelDepartmentCode() {
        return secondLevelDepartmentCode;
    }
    
    public void setSecondLevelDepartmentCode(String secondLevelDepartmentCode) {
        this.secondLevelDepartmentCode = secondLevelDepartmentCode;
    }
    
    public String getSecondLevelDepartmentName() {
        return secondLevelDepartmentName;
    }
    
    public void setSecondLevelDepartmentName(String secondLevelDepartmentName) {
        this.secondLevelDepartmentName = secondLevelDepartmentName;
    }
}