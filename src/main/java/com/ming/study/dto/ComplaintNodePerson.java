package com.ming.study.dto;

import lombok.Data;

@Data
public class ComplaintNodePerson {

    /**
     * 
     * 库存地点编码
     */
    private String inventoryDcCode;

    /**
     * 
     * 库存地点名称
     */
    private String inventoryDcName;

    /**
     * 
     * 客诉环节编码
     */
    private String nodeCode;

    /**
     * 
     * 客诉环节名称
     */
    private String nodeName;

    /**
     * 
     * 责任人id
     */
    private Long responsiblePersonId;

    /**
     * 
     * 责任人姓名
     */
    private String responsiblePersonName;
}