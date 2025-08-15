package com.ming.study.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("oms_complaint_node_config")
public class OmsComplaintNodeConfig {
    private Long id;

    private String nodeCode;

    private String nodeName;

    private String firstLevelDepartmentCode;

    private String createBy;

    private Date createTime;

    private String updateBy;

    private Date updateTime;
}