package com.ming.study.service;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.util.ListUtils;
import com.alibaba.excel.util.StringUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.google.common.collect.Lists;
import com.ming.study.dto.ComplaintNodePerson;
import com.ming.study.entity.OmsComplaintNodeConfig;
import com.ming.study.entity.UcenterUser;
import com.ming.study.mapper.OmsComplaintNodeConfigMapper;
import com.ming.study.mapper.UcenterUserMapper;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class NoModelDataListener extends AnalysisEventListener<Map<Integer, String>> {

    @Autowired
    private UcenterUserMapper ucenterUserMapper;

    @Autowired
    private OmsComplaintNodeConfigMapper omsComplaintNodeConfigMapper;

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
        Map<Integer, String> dcInfoMap = cachedDataList.get(0);
        List<ComplaintNodePerson> complaintNodePersonList = Lists.newArrayList();
        dcInfoMap.forEach((index, value) -> {
            if (index == 0) {
                return;
            }
            if (index % 2 == 0) {
                return;
            }
            for (int i = 1; i < cachedDataList.size(); i++) {
                Map<Integer, String> nodeInfoMap = cachedDataList.get(i);
                String responsiblePersonName = nodeInfoMap.get(index);
                String responsiblePersonId = nodeInfoMap.get(index + 1);
                if (StringUtils.isBlank(responsiblePersonName)) {
                    continue;
                }
                System.out.println(value);
                System.out.println(JSONObject.toJSONString(nodeInfoMap));
                ComplaintNodePerson complaintNodePerson = new ComplaintNodePerson();
                complaintNodePerson.setInventoryDcCode(value);
                complaintNodePerson.setInventoryDcName(dcInfoMap.get(index + 1));
                complaintNodePerson.setNodeName(nodeInfoMap.get(0));
                complaintNodePerson.setResponsiblePersonId(Long.valueOf(responsiblePersonId));
                complaintNodePerson.setResponsiblePersonName(responsiblePersonName);
                complaintNodePersonList.add(complaintNodePerson);
            }
        });
        Set<Long> userNums = complaintNodePersonList.stream().map(ComplaintNodePerson::getResponsiblePersonId).distinct().collect(Collectors.toSet());
        Set<String> nodeNames = complaintNodePersonList.stream().map(ComplaintNodePerson::getNodeName).distinct().collect(Collectors.toSet());
        Set<String> dcs =  complaintNodePersonList.stream().map(ComplaintNodePerson::getInventoryDcCode).distinct().collect(Collectors.toSet());
        Map<String, Long> userNumIdMap = getUserNumIdMap(userNums);
        Map<String, String> nodeNameCodeMap = getNodeNameCodeMap(nodeNames);

        System.out.println(JSON.toJSONString(dcs));

        String sqlTemplate = "INSERT INTO `csx_b2b_oms`.`complaint_node_person` (`inventory_dc_code`, `inventory_dc_name`, `node_code`, `node_name`, `responsible_person_id`, `responsible_person_name`) VALUES ('%s', '%s', '%s', '%s', %s, '%s');";
        List<String> resultList = Lists.newArrayList();
        complaintNodePersonList.forEach(item -> {
            Long userId = userNumIdMap.get(item.getResponsiblePersonId().toString());
            String nodeCode = nodeNameCodeMap.get(item.getNodeName());
            item.setResponsiblePersonId(userId);
            item.setNodeCode(nodeCode);
            String sql = String.format(sqlTemplate, item.getInventoryDcCode(), item.getInventoryDcName(), item.getNodeCode(), item.getNodeName(),
                    item.getResponsiblePersonId(), item.getResponsiblePersonName());
            resultList.add(sql);
        });
        System.out.println("###############################################");
        resultList.forEach(System.out::println);
        System.out.println("###############################################");
    }

    private Map<String, Long> getUserNumIdMap(Set<Long> userNums) throws Exception {
//        System.out.println(JSON.toJSONString(userNums));
        QueryWrapper<UcenterUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("user_number", userNums);
//        queryWrapper.eq("status", 0);
        queryWrapper.eq("del_flag", 0);
        List<UcenterUser> userList = ucenterUserMapper.selectList(queryWrapper);
        if (userList.size() != userNums.size()) {
            throw new Exception("用户数量不对");
        }
        return userList.stream().collect(Collectors.toMap(UcenterUser::getUserNumber, UcenterUser::getId));
    }

    private Map<String, String> getNodeNameCodeMap(Set<String> nodeNames) throws Exception {
//        System.out.println(JSON.toJSONString(nodeNames));
        List<OmsComplaintNodeConfig> complaintNodeConfigs = omsComplaintNodeConfigMapper.selectList(null);
        return complaintNodeConfigs.stream().collect(Collectors.toMap(OmsComplaintNodeConfig::getNodeName, OmsComplaintNodeConfig::getNodeCode, (a, b) -> a));
    }
}
