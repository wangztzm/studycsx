package com.ming.study.service;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.util.ListUtils;
import com.alibaba.excel.util.StringUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.ming.study.ComplaintNodePerson;
import com.ming.study.entity.OmsComplaintDetail;
import com.ming.study.entity.OmsComplaintNodeConfig;
import com.ming.study.entity.UcenterUser;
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
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
public class NoModelData2Listener extends AnalysisEventListener<Map<Integer, String>> {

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
        Map<String, Map<Integer, String>> excelInfoMap = Maps.newHashMap();
        Set<String> complaintTypeCodes = new HashSet<>();
        cachedDataList.forEach(item -> {
            complaintTypeCodes.add(item.get(2));
            excelInfoMap.put(item.get(2), item);
        });
        List<OmsComplaintDetail> omsComplaintDetails = this.getList(complaintTypeCodes);
        omsComplaintDetails = omsComplaintDetails.stream().filter(item-> Objects.nonNull(item.getComplaintTypeCode()) && complaintTypeCodes.contains(item.getComplaintTypeCode())).sorted(Comparator.comparing(OmsComplaintDetail::getId)).collect(Collectors.toList());
        String sqlTemplate = "UPDATE `csx_b2b_oms`.`complaint_detail` SET `first_level_reason_code` = '%s', `first_level_reason` = '%s', `second_level_reason_code` = '%s', `second_level_reason` = '%s' WHERE `id` = %s;";
        List<String> resultList = Lists.newArrayList();
        omsComplaintDetails.forEach(item -> {
            Map<Integer, String> data = excelInfoMap.get(item.getComplaintTypeCode());
            String firstLevelReasonCode = data.get(4);
            String firstLevelReason = data.get(5);
            String secondLevelReasonCode = data.get(6);
            String secondLevelReason = data.get(7);
            String sql = String.format(sqlTemplate, firstLevelReasonCode, firstLevelReason, secondLevelReasonCode, secondLevelReason,
                    item.getId());
            resultList.add(sql);
        });
        System.out.println("###############################################");
        resultList.forEach(System.out::println);
        System.out.println("###############################################");
    }

    private List<OmsComplaintDetail> getList(Set<String> complaintTypeCodes) throws Exception {
        QueryWrapper<OmsComplaintDetail> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("complaint_type_code", complaintTypeCodes);

        List<OmsComplaintDetail> complaintDetails = omsComplaintDetailMapper.selectList(null);
        return complaintDetails;
    }
}
