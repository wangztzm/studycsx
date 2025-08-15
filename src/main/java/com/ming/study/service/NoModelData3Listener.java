package com.ming.study.service;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.util.ListUtils;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ming.study.entity.OmsComplaintDetail;
import com.ming.study.mapper.OmsComplaintDetailMapper;
import com.ming.study.mapper.OmsComplaintNodeConfigMapper;
import com.ming.study.mapper.UcenterUserMapper;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class NoModelData3Listener extends AnalysisEventListener<Map<Integer, String>> {

    @Autowired
    private UcenterUserMapper ucenterUserMapper;

    @Autowired
    private OmsComplaintNodeConfigMapper omsComplaintNodeConfigMapper;

    @Autowired
    private OmsComplaintDetailMapper omsComplaintDetailMapper;

    /**
     * 每隔5条存储数据库，实际使用中可以100条，然后清理list ，方便内存回收
     */
    private static final int BATCH_COUNT = 1000;
    private List<Map<Integer, String>> cachedDataList = ListUtils.newArrayListWithExpectedSize(BATCH_COUNT);

    @SneakyThrows
    @Override
    public void invoke(Map<Integer, String> data, AnalysisContext context) {
        log.info("解析到一条数据:{}", JSONObject.toJSONString(data));
        cachedDataList.add(data);
        if (cachedDataList.size() >= BATCH_COUNT) {
//            saveData();
            generateData();
            cachedDataList = ListUtils.newArrayListWithExpectedSize(BATCH_COUNT);
        }
    }

    @SneakyThrows
    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
//        saveData();
        generateData();
        log.info("所有数据解析完成！");
    }

    /**
     * 加上存储数据库
     */
    private void saveData() {
        log.info("{}条数据，开始存储数据库！", cachedDataList.size());
        log.info("存储数据库成功！");
    }

    /**
     * 加上存储数据库
     */
    private void generateData() throws Exception {
        String template = "{\"afterSaleOrderNo\":\"%s\",\"batchNo\":\"%s\",\"cancelFlag\":true,\"items\":[{\"cancelRemark\":\"%s\",\"deliveryType\":0,\"productCode\":\"%s\"}],\"replenishmentNo\":\"%s\",\"updateTime\":1713264754000,\"userId\":%s}";

        System.out.println("###############################################");
        cachedDataList.forEach(item -> {
            String sql = String.format(template, item.get(0), item.get(6), item.get(4), item.get(3), item.get(2), item.get(7));
            System.out.println(sql);
        });
        System.out.println("###############################################");
    }

}
