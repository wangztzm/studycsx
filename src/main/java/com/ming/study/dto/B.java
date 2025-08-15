package com.ming.study.dto;

import lombok.Data;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Component
public class B {
//    @Resource
//    private A a;

    private String userNameB;

    private Date today;

    BigDecimal b;
}
