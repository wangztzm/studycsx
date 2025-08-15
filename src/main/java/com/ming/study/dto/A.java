package com.ming.study.dto;

import com.ming.study.annotation.BusinessNotificationAnnotation;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
//import org.springframework.transaction.annotation.Transactional;

@Data
@Component
public class A implements IA {
//
//    @Resource
//    private B b;

    private String userNameA;

    private Date today;

    BigDecimal signQty;

    String approveQty;

    String productCode;

    private LocalDate localDate;

    @Override
    @BusinessNotificationAnnotation(code = 0)
//    @Transactional
    public void printA (String s) {
        System.out.println("printA");
    }
}
