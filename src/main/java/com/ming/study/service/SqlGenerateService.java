package com.ming.study.service;

import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.TreeMap;
import java.util.stream.Stream;

@Service
@Slf4j
public class SqlGenerateService {

    public void generateSql() {
        String fileName = "D://diff/sqlData.txt";
        List<String> resultList = Lists.newArrayList();
        TreeMap<Integer, LinkedHashSet<Integer>> parentMap = new TreeMap();
        LinkedHashSet<Integer> noneDirectSet = new LinkedHashSet<>();
        noneDirectSet.add(1);
        noneDirectSet.add(2);
        noneDirectSet.add(3);
        parentMap.put(0, noneDirectSet);
        LinkedHashSet<Integer> directSet = new LinkedHashSet<>();
        directSet.add(1);
        directSet.add(3);
        parentMap.put(2, directSet);
        try (Stream<String> stream = Files.lines(Paths.get(fileName))) {
            stream.forEach(line -> {
                List<String> list = new ArrayList<>(Arrays.asList(line.split("\t")));
                String template = "INSERT INTO `supply_refund_config` (`inventory_dc_code`, `inventory_dc_name`, `delivery_type`, `product_type`, `price_compare_type`, `product_price`, `status`, `create_by`, `create_time`, `update_by`, `update_time`) VALUES ('%s', '%s', %s, %s, %s, %s, %s, '%s', '%s', '%s', '%s');";
                parentMap.forEach((deliveryType, productTypeSet) -> {
                    productTypeSet.forEach(productType -> {
                        String sql = String.format(template, list.get(1), list.get(2), deliveryType, productType, list.get(3), list.get(4),
                                list.get(5), list.get(6), list.get(7), list.get(8), list.get(9));
                        resultList.add(sql);
                    });
                });
            });
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println("#########################################################################");
        resultList.forEach(System.out::println);
        System.out.println("#########################################################################");
    }

}
