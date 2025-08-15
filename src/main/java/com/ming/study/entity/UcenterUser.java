package com.ming.study.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("ucenter_user")
public class UcenterUser {

    private Long id;

    private String userNumber;

    private String name;
}
