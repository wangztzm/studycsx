package com.ming.study.entity;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;

@Data
public class OmsComplaintDetail {
    private Long id;

    private String complaintNo;

    private String saleOrderNo;

    private String customerCode;

    private String customerName;

    private String subCustomerCode;

    private String subCustomerName;

    private String companyCode;

    private String companyName;

    private String inventoryDcCode;

    private String inventoryDcName;

    private Integer requireDeliveryDate;

    private Integer complaintDimension;

    private String complaintTypeName;

    private String complaintTypeCode;

    private String productCode;

    private String productName;

    private BigDecimal qty;

    private String unit;

    private BigDecimal purchaseQty;

    private String purchaseUnit;

    private BigDecimal purchaseUnitRate;

    private BigDecimal salePrice;

    private BigDecimal complaintPrice;

    private String complaintDescribe;

    private String evidenceImgs;

    private Integer channelType;

    private Long responsiblePersonId;

    private String responsiblePersonName;

    private Long designeeId;

    private String designeeName;

    private Integer complaintStatus;

    private Long createById;

    private String createBy;

    private Date createTime;

    private String updateBy;

    private Date updateTime;

    private Date complaintTime;

    private String replenishmentNo;

    private String refundNo;

    private String cancelReason;

    private String processDescribe;

    private Integer needProcess;

    private String generateReason;

    private String processResult;

    private Integer complaintUnit;

    private Integer complaintLevel;

    /**
     *
     * 是否新客诉流程标识:0-否 1-是
     */
    private Integer isNewCustomComplaint;

    /**
     *
     * 客诉来源:1-单独发起客诉单 2-客退单生成 3-补货单生成
     */
    private Integer complaintSource;

    /**
     *
     * 一级原因编码
     */
    private String firstLevelReasonCode;

    /**
     *
     * 一级原因
     */
    private String firstLevelReason;

    /**
     *
     * 二级原因编码
     */
    private String secondLevelReasonCode;

    /**
     *
     * 二级原因
     */
    private String secondLevelReason;

    /**
     *
     * 成本归属部门编码
     */
    private String costDepartmentCode;

    /**
     *
     * 成本归属部门名称
     */
    private String costDepartmentName;

    /**
     *
     * 关联单号
     */
    private String relationOrderNo;
}