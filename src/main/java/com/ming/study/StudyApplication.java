package com.ming.study;

import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ming.study.service.ExcelService;
import com.ming.study.service.FileDataDiffService;
import com.ql.util.express.ExpressRunner;
import org.apache.commons.collections4.CollectionUtils;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;


@SpringBootApplication
@MapperScan(basePackages = "com.ming.**.mapper")
@EnableTransactionManagement
public class StudyApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext configurableApplicationContext = SpringApplication.run(StudyApplication.class, args);
//        FileDataDiffService fileDataDiffService = (FileDataDiffService)configurableApplicationContext.getBean("fileDataDiffService");
//        fileDataDiffService.fileDataDiff();
//
//        LocalDate localDate = LocalDate.now().plusMonths(-8);
//        String sss = localDate.format(DateTimeFormatter.ofPattern("yyyyMM"));


//        ExcelService excelService = (ExcelService)configurableApplicationContext.getBean("excelService");
//        excelService.noModelRead();
        // 文件中数据差异
//        fileDataDiff();
        // 拼sql语句
//        generateSql();

//        List<A> list = Lists.newArrayList();
//        LocalDate localDate = LocalDate.now();
//        A a1 = new A();
//        a1.setUserNameA("a1");
//        a1.setProductCode("ap1");
//        a1.setSignQty(new BigDecimal(1));
//        list.add(a1);
//
//        A a2 = new A();
//        a2.setUserNameA("a2");
//        a2.setProductCode("ap2");
//        a2.setSignQty(new BigDecimal(2));
//
//        list.add(a2);
//
//        A a3 = new A();
//        a3.setUserNameA("a2");
//        a3.setProductCode("ap2");
//        a3.setSignQty(new BigDecimal(3));
//
//        list.add(a3);
//
//        BigDecimal signQty1 = list.stream().map(A::getSignQty).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);


//        list = list.stream().collect(Collectors.collectingAndThen(
//                Collectors.toMap(item -> Joiner.on("-").join(item.getUserNameA(), item.getProductCode()), Function.identity(), (a, b) -> a),
//                map -> new ArrayList<>(map.values())
//        ));
        System.out.println("1111");
    }

    public static void ttt() {
        List<Long> toWmsConfirmProofIdListTmp = Lists.newArrayList();
        List<Long> toScmConfirmProofIdListTmp = Lists.newArrayList();
        toScmConfirmProofIdListTmp.add(221L);
        toScmConfirmProofIdListTmp.add(222L);
        List<Long> toCrmConfirmProofIdListTmp = Lists.newArrayList();
//        toCrmConfirmProofIdListTmp.add(331L);
//        toCrmConfirmProofIdListTmp.add(332L);

        List<Long> toScmConfirmProofIdList = new ArrayList<>();
        List<Long> toCrmConfirmProofIdList = new ArrayList<>();

        // 确认凭证按责任方分组，状态传失效，上面更新为失效了。
        Map<Integer, List<Long>> rejectIdsMap = Maps.newHashMap();
        rejectIdsMap.put(1, toWmsConfirmProofIdListTmp);
        rejectIdsMap.put(2, toScmConfirmProofIdListTmp);
        rejectIdsMap.put(3, toCrmConfirmProofIdListTmp);

        toScmConfirmProofIdList = rejectIdsMap.get(2);
        toCrmConfirmProofIdList = rejectIdsMap.get(3);

        // 历史数据来源是采购的也驳回到crm
        toCrmConfirmProofIdList.addAll(toScmConfirmProofIdList);
        toScmConfirmProofIdList = Lists.newArrayList();

        System.out.println("sssssssss");

    }

}