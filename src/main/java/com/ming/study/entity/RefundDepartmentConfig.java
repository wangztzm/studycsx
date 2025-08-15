package com.ming.study.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class RefundDepartmentConfig {

    @ExcelProperty(value = "配送方式: 0-非直送 1-配送",index = 0)
    private String deliveryType;

    @ExcelProperty(value = "商品归属部门: 1-委外品 2-工厂品 3-物流品",index = 1)
    private String productType;

    @ExcelProperty(value = "一级退货原因编码", index = 2)
    private String firstLevelReasonCode;

    @ExcelProperty(value = "一级退货原因", index = 3)
    private String firstLevelReason;

    @ExcelProperty(value = "二级退货原因编码", index = 4)
    private String secondLevelReasonCode;

    @ExcelProperty(value = "二级退货原因", index = 5)
    private String secondLevelReason;

    @ExcelProperty(value = "部门编码", index = 6)
    private String departmentCode;

    @ExcelProperty(value = "部门名称", index = 7)
    private String departmentName;

    /**
     *
     * 二级部门编码
     */
    @ExcelProperty(value = "二级部门编码", index = 8)
    private String secondLevelDepartmentCode;

    /**
     *
     * 二级部门名称
     */
    @ExcelProperty(value = "二级部门名称", index = 9)
    private String secondLevelDepartmentName;

    @ExcelProperty(value = "商品管理大类运算标识：0-不限 1-包含 2-不包含", index = 10)
    private String bigManagementClassifyFlag;

    @ExcelProperty(value = "商品管理大类编码信息", index = 11)
    private String bigManagementClassifyCodes;

    @ExcelProperty(value = "商品管理大类信息JSON格式", index = 12)
    private String bigManagementClassifyInfo;

    @ExcelProperty(value = "是否按时送达：0-不限 1-是 2-否", index = 13)
    private Integer deliveredOnTimeFlag;

    @ExcelProperty(value = "检测报告是否上传：0-不限 1-是 2-否", index = 14)
    private Integer testReportUploadFlag;

    @ExcelProperty(value = "是否有投线记录：0-不限 1-是 2-否", index = 15)
    private Integer throwLineFlag;
}