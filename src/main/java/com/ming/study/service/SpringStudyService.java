package com.ming.study.service;

import com.ming.study.dto.A;
import com.ming.study.dto.IA;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class SpringStudyService {

    public static void springStudyTest(ConfigurableApplicationContext configurableApplicationContext) {
        List<A> list = new ArrayList();
        IA a = (IA) configurableApplicationContext.getBean("a");
        a.printA("xxx");
        String s = "testa";
        System.out.println(s);

        A a1 = new A();
        a1.setUserNameA("a1");
        a1.setSignQty(new BigDecimal(1));
        a1.setProductCode("11");
        a1.setApproveQty("1.156");
        list.add(a1);

        A a2 = new A();
        a2.setUserNameA("a2");
        a2.setSignQty(new BigDecimal(2));
        a2.setProductCode("22");
        a2.setApproveQty("2.23");
        list.add(a2);

        A a3 = new A();
        a3.setUserNameA("a1");
        a3.setSignQty(new BigDecimal(3));
        a3.setProductCode("33");
        a3.setApproveQty("3");
        list.add(a3);
    }
}
