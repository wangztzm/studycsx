package com.ming.study.controller;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.enums.CellExtraTypeEnum;
import com.alibaba.excel.metadata.CellExtra;
import com.alibaba.fastjson.JSON;
import com.ming.study.entity.RefundDepartmentConfig;
import com.ming.study.entity.ReasonData;
import com.ming.study.entity.DepartmentData;
import com.ming.study.service.CustomAnalysisEventListener;
import com.ming.study.service.DeptConfigExcelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.util.StringUtils;
import com.alibaba.excel.EasyExcel;

/**
 * Excel文件处理控制器
 */
@RestController
@RequestMapping("/excel")
@Slf4j
public class ExcelController {

    private static final int HEAD_ROW_NUM = 1;

    @Autowired
    private DeptConfigExcelService deptConfigExcelService;

    /**
     * 使用现有ExcelProperty注解定义读取退货判责部门配置Excel文件
     * @param filePath Excel文件路径（可选，默认使用指定路径）
     * @return RefundDepartmentConfig对象列表
     */
    @GetMapping("/readDeptConfigWithExistingAnnotations")
    public List<RefundDepartmentConfig> readDeptConfigWithExistingAnnotations(
            @RequestParam(value = "filePath", required = false) String filePath) {
        
        // 如果没有提供文件路径，使用默认路径
        if (filePath == null || filePath.trim().isEmpty()) {
            filePath = "D:\\testdata\\dept\\退货判责部门配置例子-202508-04.xlsx";
        }
        
        log.info("开始使用现有ExcelProperty注解读取Excel文件: {}", filePath);
        
        try {
            List<RefundDepartmentConfig> result = deptConfigExcelService.readExcelWithExistingAnnotations(filePath);
            log.info("Excel文件读取成功，返回配置对象数量: {}", result.size());
            return result;
        } catch (Exception e) {
            log.error("读取Excel文件失败: {}", e.getMessage(), e);
            throw new RuntimeException("读取Excel文件失败: " + e.getMessage());
        }
    }

    /**
     * 使用现有ExcelProperty注解定义读取退货判责部门配置Excel文件
     * @param filePath Excel文件路径（可选，默认使用指定路径）
     * @return RefundDepartmentConfig对象列表
     */
    @GetMapping("/readDeptConfigWithExistingAnnotations2")
    public List<RefundDepartmentConfig> readDeptConfigWithExistingAnnotations2(
            @RequestParam(value = "filePath", required = false) String filePath) {

        // 如果没有提供文件路径，使用默认路径
        if (filePath == null || filePath.trim().isEmpty()) {
            filePath = "D:\\testdata\\dept\\退货判责部门配置例子-202508-04.xlsx";
        }

        log.info("开始使用现有ExcelProperty注解读取Excel文件: {}", filePath);

        try {
            List<RefundDepartmentConfig> excelDataList;
            CustomAnalysisEventListener listener = new CustomAnalysisEventListener(HEAD_ROW_NUM);
            EasyExcel.read(filePath, RefundDepartmentConfig.class, listener).extraRead(CellExtraTypeEnum.MERGE).sheet().doRead();
            excelDataList = listener.getList();
            List<CellExtra> cellExtraList = listener.getCellExtraList();
            if (cellExtraList != null && cellExtraList.size() > 0) {
                mergeExcelData(excelDataList, cellExtraList, HEAD_ROW_NUM);
            }
            // 对excelDataList进行额外处理
            List<RefundDepartmentConfig> processedDataList = processExcelDataList(excelDataList);
            log.info("Excel文件读取成功，原始数据数量: {}，处理后数据数量: {}", excelDataList.size(), processedDataList.size());
            
            // 验证原因数据
            validateReasonData(processedDataList);
            
            // 验证部门数据
            validateDepartmentData(processedDataList);
            
            // 生成INSERT语句
            generateInsertStatements(processedDataList);
            
            return processedDataList;
        } catch (Exception e) {
            log.error("读取Excel文件失败: {}", e.getMessage(), e);
            throw new RuntimeException("读取Excel文件失败: " + e.getMessage());
        }
    }

    private void mergeExcelData(List<RefundDepartmentConfig> excelDataList, List<CellExtra> cellExtraList, int headRowNum) {
        cellExtraList.forEach(cellExtra -> {
            int firstRowIndex = cellExtra.getFirstRowIndex() - headRowNum;
            int lastRowIndex = cellExtra.getLastRowIndex() - headRowNum;
            int firstColumnIndex = cellExtra.getFirstColumnIndex();
            int lastColumnIndex = cellExtra.getLastColumnIndex();
            //获取初始值
            Object initValue = getInitValueFromList(firstRowIndex, firstColumnIndex, excelDataList);
            //设置值
            for (int i = firstRowIndex; i <= lastRowIndex; i++) {
                for (int j = firstColumnIndex; j <= lastColumnIndex; j++) {
                    setInitValueToList(initValue, i, j, excelDataList);
                }
            }
        });
    }
    private void setInitValueToList(Object filedValue, Integer rowIndex, Integer columnIndex, List<RefundDepartmentConfig> data) {
        RefundDepartmentConfig object = data.get(rowIndex);
        for (Field field : object.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            ExcelProperty annotation = field.getAnnotation(ExcelProperty.class);
            if (annotation != null) {
                if (annotation.index() == columnIndex) {
                    try {
                        field.set(object, filedValue);
                        break;
                    } catch (IllegalAccessException e) {
                        log.error("设置合并单元格的值异常：{}", e.getMessage());
                    }
                }
            }
        }
    }
    private Object getInitValueFromList(Integer firstRowIndex, Integer firstColumnIndex, List<RefundDepartmentConfig> data) {
        Object filedValue = null;
        RefundDepartmentConfig object = data.get(firstRowIndex);
        for (Field field : object.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            ExcelProperty annotation = field.getAnnotation(ExcelProperty.class);
            if (annotation != null) {
                if (annotation.index() == firstColumnIndex) {
                    try {
                        filedValue = field.get(object);
                        break;
                    } catch (IllegalAccessException e) {
                        log.error("设置合并单元格的初始值异常：{}", e.getMessage());
                    }
                }
            }
        }
        return filedValue;
    }

    /**
     * 处理Excel数据列表，对departmentCode和productType进行斜杠分割处理
     * @param excelDataList 原始Excel数据列表
     * @return 处理后的数据列表
     */
    private List<RefundDepartmentConfig> processExcelDataList(List<RefundDepartmentConfig> excelDataList) {
        List<RefundDepartmentConfig> processedList = new ArrayList<>();
        
        for (RefundDepartmentConfig config : excelDataList) {
            log.debug("处理原始数据: departmentCode={}, departmentName={}, productType={}", 
                config.getDepartmentCode(), config.getDepartmentName(), config.getProductType());
            
            List<RefundDepartmentConfig> expandedConfigs = expandConfigData(config);
            
            log.debug("拆分后生成{}条数据", expandedConfigs.size());
            for (int i = 0; i < expandedConfigs.size(); i++) {
                RefundDepartmentConfig expanded = expandedConfigs.get(i);
                log.debug("  拆分数据[{}]: departmentCode={}, departmentName={}, productType={}", 
                    i + 1, expanded.getDepartmentCode(), expanded.getDepartmentName(), expanded.getProductType());
            }
            
            processedList.addAll(expandedConfigs);
        }
        
        return processedList;
    }

    /**
     * 展开单个配置数据，处理departmentCode/departmentName和productType的斜杠分割
     * @param config 原始配置数据
     * @return 展开后的配置数据列表
     */
    private List<RefundDepartmentConfig> expandConfigData(RefundDepartmentConfig config) {
        List<RefundDepartmentConfig> resultList = new ArrayList<>();
        
        // 检查是否需要拆分departmentCode
        boolean needDeptSplit = needsSplit(config.getDepartmentCode());
        // 检查是否需要拆分productType
        boolean needProductSplit = needsSplit(config.getProductType());
        
        if (needDeptSplit && needProductSplit) {
            // 两个都需要拆分，先拆分部门，再对每个拆分结果拆分产品类型
            log.debug("需要同时拆分部门和产品类型");
            List<RefundDepartmentConfig> deptExpandedList = expandByDepartment(config);
            log.debug("部门拆分后得到{}条数据", deptExpandedList.size());
            for (RefundDepartmentConfig deptConfig : deptExpandedList) {
                List<RefundDepartmentConfig> productExpandedList = expandByProductType(deptConfig);
                log.debug("产品类型拆分后得到{}条数据", productExpandedList.size());
                resultList.addAll(productExpandedList);
            }
        } else if (needDeptSplit) {
            // 只需要拆分部门
            log.debug("只需要拆分部门");
            List<RefundDepartmentConfig> deptList = expandByDepartment(config);
            log.debug("部门拆分后得到{}条数据", deptList.size());
            resultList.addAll(deptList);
        } else if (needProductSplit) {
            // 只需要拆分产品类型
            log.debug("只需要拆分产品类型");
            List<RefundDepartmentConfig> productList = expandByProductType(config);
            log.debug("产品类型拆分后得到{}条数据", productList.size());
            resultList.addAll(productList);
        } else {
            // 都不需要拆分，直接返回原数据
            log.debug("不需要拆分，直接返回原数据");
            resultList.add(config);
        }
        
        return resultList;
    }
    
    /**
     * 检查字符串是否需要斜杠分割
     * @param value 待检查的字符串
     * @return 是否需要分割
     */
    private boolean needsSplit(String value) {
        return StringUtils.hasText(value) && value.contains("/");
    }
    
    /**
     * 按部门信息展开配置数据
     * @param config 原始配置数据
     * @return 按部门展开后的配置数据列表
     */
    private List<RefundDepartmentConfig> expandByDepartment(RefundDepartmentConfig config) {
        List<RefundDepartmentConfig> resultList = new ArrayList<>();
        
        // 处理departmentCode和departmentName的斜杠分割
        List<DepartmentInfo> departmentInfos = parseDepartmentInfo(config.getDepartmentCode(), config.getDepartmentName());
        
        for (DepartmentInfo deptInfo : departmentInfos) {
            RefundDepartmentConfig newConfig = copyConfig(config);
            newConfig.setDepartmentCode(deptInfo.getCode());
            newConfig.setDepartmentName(deptInfo.getName());
            resultList.add(newConfig);
        }
        
        return resultList;
    }
    
    /**
     * 按产品类型展开配置数据
     * @param config 原始配置数据
     * @return 按产品类型展开后的配置数据列表
     */
    private List<RefundDepartmentConfig> expandByProductType(RefundDepartmentConfig config) {
        List<RefundDepartmentConfig> resultList = new ArrayList<>();
        
        // 处理productType的斜杠分割
        List<String> productTypes = parseSlashSeparatedValues(config.getProductType());
        
        for (String productType : productTypes) {
            RefundDepartmentConfig newConfig = copyConfig(config);
            newConfig.setProductType(productType);
            resultList.add(newConfig);
        }
        
        return resultList;
    }

    /**
     * 解析部门信息，处理departmentCode和departmentName的斜杠分割
     * @param departmentCode 部门编码（可能包含斜杠分割）
     * @param departmentName 部门名称（可能包含斜杠分割）
     * @return 部门信息列表
     */
    private List<DepartmentInfo> parseDepartmentInfo(String departmentCode, String departmentName) {
        List<DepartmentInfo> departmentInfos = new ArrayList<>();
        
        List<String> codes = parseSlashSeparatedValues(departmentCode);
        List<String> names = parseSlashSeparatedValues(departmentName);
        
        // 确保codes和names的数量一致，如果不一致，以较小的数量为准
        int size = Math.min(codes.size(), names.size());
        
        for (int i = 0; i < size; i++) {
            DepartmentInfo deptInfo = new DepartmentInfo();
            deptInfo.setCode(codes.get(i));
            deptInfo.setName(names.get(i));
            departmentInfos.add(deptInfo);
        }
        
        // 如果没有有效的部门信息，返回原始值
        if (departmentInfos.isEmpty()) {
            DepartmentInfo deptInfo = new DepartmentInfo();
            deptInfo.setCode(departmentCode);
            deptInfo.setName(departmentName);
            departmentInfos.add(deptInfo);
        }
        
        return departmentInfos;
    }

    /**
     * 解析斜杠分割的字符串值
     * @param value 可能包含斜杠分割的字符串
     * @return 分割后的字符串列表
     */
    private List<String> parseSlashSeparatedValues(String value) {
        List<String> values = new ArrayList<>();
        
        if (!StringUtils.hasText(value)) {
            values.add(""); // 添加空字符串以确保至少有一个值
            return values;
        }
        
        String[] parts = value.split("/");
        for (String part : parts) {
            values.add(part.trim());
        }
        
        return values;
    }

    /**
     * 复制配置对象
     * @param source 源配置对象
     * @return 复制的配置对象
     */
    private RefundDepartmentConfig copyConfig(RefundDepartmentConfig source) {
        RefundDepartmentConfig target = new RefundDepartmentConfig();
        target.setDeliveryType(source.getDeliveryType());
        target.setProductType(source.getProductType());
        target.setFirstLevelReasonCode(source.getFirstLevelReasonCode());
        target.setFirstLevelReason(source.getFirstLevelReason());
        target.setSecondLevelReasonCode(source.getSecondLevelReasonCode());
        target.setSecondLevelReason(source.getSecondLevelReason());
        target.setDepartmentCode(source.getDepartmentCode());
        target.setDepartmentName(source.getDepartmentName());
        target.setSecondLevelDepartmentCode(source.getSecondLevelDepartmentCode());
        target.setSecondLevelDepartmentName(source.getSecondLevelDepartmentName());
        target.setBigManagementClassifyFlag(source.getBigManagementClassifyFlag());
        target.setBigManagementClassifyCodes(source.getBigManagementClassifyCodes());
        target.setBigManagementClassifyInfo(source.getBigManagementClassifyInfo());
        target.setDeliveredOnTimeFlag(source.getDeliveredOnTimeFlag());
        target.setTestReportUploadFlag(source.getTestReportUploadFlag());
        target.setThrowLineFlag(source.getThrowLineFlag());
        return target;
    }

    /**
     * 部门信息内部类
     */
    private static class DepartmentInfo {
        private String code;
        private String name;
        
        public String getCode() {
            return code;
        }
        
        public void setCode(String code) {
            this.code = code;
        }
        
        public String getName() {
            return name;
        }
        
        public void setName(String name) {
            this.name = name;
        }
    }
    
    /**
     * 验证原因数据是否存在于生产环境原因数据文件中
     * @param processedDataList 处理后的数据列表
     */
    private void validateReasonData(List<RefundDepartmentConfig> processedDataList) {
        String reasonDataFilePath = "D:\\testdata\\dept\\生产环境原因数据.xlsx";
        
        try {
            // 读取生产环境原因数据
            List<ReasonData> reasonDataList = EasyExcel.read(reasonDataFilePath)
                    .head(ReasonData.class)
                    .sheet()
                    .doReadSync();
            
            log.info("读取生产环境原因数据文件成功，共{}条数据", reasonDataList.size());
            
            // 构建原因数据的Set集合用于快速查找
             Set<String> reasonCodes = new HashSet<>();
             Set<String> reasonNames = new HashSet<>();
             
             // 构建编码与名称的映射关系
             Map<String, String> codeToNameMap = new HashMap<>();
             
             for (ReasonData reasonData : reasonDataList) {
                 if (StringUtils.hasText(reasonData.getReasonCode())) {
                     String code = reasonData.getReasonCode().trim();
                     reasonCodes.add(code);
                     if (StringUtils.hasText(reasonData.getReasonName())) {
                         codeToNameMap.put(code, reasonData.getReasonName().trim());
                     }
                 }
                 if (StringUtils.hasText(reasonData.getReasonName())) {
                     reasonNames.add(reasonData.getReasonName().trim());
                 }
             }
             
             // 调试：输出构建的Set集合大小
             log.debug("构建的原因数据集合大小: 原因编码={}, 原因名称={}", 
                 reasonCodes.size(), reasonNames.size());
             
             // 调试：输出部分原因数据
              log.debug("原因编码前10个: {}", 
                  reasonCodes.stream().limit(10).collect(Collectors.toList()));
              log.debug("原因名称前10个: {}", 
                  reasonNames.stream().limit(10).collect(Collectors.toList()));
            
            // 检查processedDataList中的数据
             Set<String> missingFirstLevelReasonCodes = new HashSet<>();
             Set<String> missingFirstLevelReasons = new HashSet<>();
             Set<String> missingSecondLevelReasonCodes = new HashSet<>();
             Set<String> missingSecondLevelReasons = new HashSet<>();
             Set<String> inconsistentFirstLevelMappings = new HashSet<>();
             Set<String> inconsistentSecondLevelMappings = new HashSet<>();
             
             for (RefundDepartmentConfig config : processedDataList) {
                 // 检查一级原因编码
                 if (StringUtils.hasText(config.getFirstLevelReasonCode()) && 
                     !reasonCodes.contains(config.getFirstLevelReasonCode().trim())) {
                     missingFirstLevelReasonCodes.add(config.getFirstLevelReasonCode().trim());
                 }
                 
                 // 检查一级原因
                 if (StringUtils.hasText(config.getFirstLevelReason()) && 
                     !reasonNames.contains(config.getFirstLevelReason().trim())) {
                     missingFirstLevelReasons.add(config.getFirstLevelReason().trim());
                 }
                 
                 // 检查二级原因编码
                 if (StringUtils.hasText(config.getSecondLevelReasonCode())) {
                     String trimmedCode = config.getSecondLevelReasonCode().trim();
                     if (!reasonCodes.contains(trimmedCode)) {
                         missingSecondLevelReasonCodes.add(trimmedCode);
                         if (missingSecondLevelReasonCodes.size() <= 3) {
                             log.debug("发现缺失的二级原因编码: [{}], 是否在集合中: {}", trimmedCode, reasonCodes.contains(trimmedCode));
                         }
                     }
                 }
                 
                 // 检查二级原因
                 if (StringUtils.hasText(config.getSecondLevelReason())) {
                     String trimmedReason = config.getSecondLevelReason().trim();
                     if (!reasonNames.contains(trimmedReason)) {
                         missingSecondLevelReasons.add(trimmedReason);
                         if (missingSecondLevelReasons.size() <= 3) {
                             log.debug("发现缺失的二级原因: [{}], 是否在集合中: {}", trimmedReason, reasonNames.contains(trimmedReason));
                         }
                     }
                 }
                 
                 // 检查一级原因编码与名称的一致性
                 if (StringUtils.hasText(config.getFirstLevelReasonCode()) && 
                     StringUtils.hasText(config.getFirstLevelReason())) {
                     String code = config.getFirstLevelReasonCode().trim();
                     String name = config.getFirstLevelReason().trim();
                     String expectedName = codeToNameMap.get(code);
                     if (expectedName != null && !expectedName.equals(name)) {
                         inconsistentFirstLevelMappings.add(String.format("编码[%s]对应名称应为[%s]，实际为[%s]", code, expectedName, name));
                     }
                 }
                 
                 // 检查二级原因编码与名称的一致性
                 if (StringUtils.hasText(config.getSecondLevelReasonCode()) && 
                     StringUtils.hasText(config.getSecondLevelReason())) {
                     String code = config.getSecondLevelReasonCode().trim();
                     String name = config.getSecondLevelReason().trim();
                     String expectedName = codeToNameMap.get(code);
                     if (expectedName != null && !expectedName.equals(name)) {
                         inconsistentSecondLevelMappings.add(String.format("编码[%s]对应名称应为[%s]，实际为[%s]", code, expectedName, name));
                     }
                 }
             }
            
            // 输出检查结果
             log.info("=== 原因数据验证结果 ===");
             
             // 存在性检查结果
             if (!missingFirstLevelReasonCodes.isEmpty()) {
                 log.warn("不存在的一级原因编码({})个: {}", missingFirstLevelReasonCodes.size(), missingFirstLevelReasonCodes);
             } else {
                 log.info("所有一级原因编码都存在");
             }
             
             if (!missingFirstLevelReasons.isEmpty()) {
                 log.warn("不存在的一级原因({})个: {}", missingFirstLevelReasons.size(), missingFirstLevelReasons);
             } else {
                 log.info("所有一级原因都存在");
             }
             
             if (!missingSecondLevelReasonCodes.isEmpty()) {
                 log.warn("不存在的二级原因编码({})个: {}", missingSecondLevelReasonCodes.size(), missingSecondLevelReasonCodes);
             } else {
                 log.info("所有二级原因编码都存在");
             }
             
             if (!missingSecondLevelReasons.isEmpty()) {
                 log.warn("不存在的二级原因({})个: {}", missingSecondLevelReasons.size(), missingSecondLevelReasons);
             } else {
                 log.info("所有二级原因都存在");
             }
             
             // 一致性检查结果
             log.info("=== 编码与名称一致性验证结果 ===");
             
             if (!inconsistentFirstLevelMappings.isEmpty()) {
                 log.warn("一级原因编码与名称不一致({})个:", inconsistentFirstLevelMappings.size());
                 for (String inconsistency : inconsistentFirstLevelMappings) {
                     log.warn("  {}", inconsistency);
                 }
             } else {
                 log.info("所有一级原因编码与名称都一致");
             }
             
             if (!inconsistentSecondLevelMappings.isEmpty()) {
                 log.warn("二级原因编码与名称不一致({})个:", inconsistentSecondLevelMappings.size());
                 for (String inconsistency : inconsistentSecondLevelMappings) {
                     log.warn("  {}", inconsistency);
                 }
             } else {
                 log.info("所有二级原因编码与名称都一致");
             }
             
             // 总体结果
             int totalMissing = missingFirstLevelReasonCodes.size() + missingFirstLevelReasons.size() + 
                               missingSecondLevelReasonCodes.size() + missingSecondLevelReasons.size();
             int totalInconsistent = inconsistentFirstLevelMappings.size() + inconsistentSecondLevelMappings.size();
             
             if (totalMissing == 0 && totalInconsistent == 0) {
                 log.info("✅ 所有原因数据都在生产环境原因数据文件中存在且编码与名称一致");
             } else {
                 log.warn("❌ 发现{}个不存在的原因数据项，{}个编码与名称不一致的数据项", totalMissing, totalInconsistent);
             }
            
        } catch (Exception e) {
            log.error("验证原因数据时发生错误: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 验证部门数据
     */
    private void validateDepartmentData(List<RefundDepartmentConfig> processedDataList) {
        try {
            log.info("开始验证部门数据...");
            
            // 读取生产环境部门数据文件
            String departmentFilePath = "D:\\testdata\\dept\\生产环境部门数据.xlsx";
            List<DepartmentData> departmentDataList = EasyExcel.read(departmentFilePath)
                .head(DepartmentData.class)
                .sheet()
                .doReadSync();
            
            log.info("读取生产环境部门数据文件成功，共{}条数据", departmentDataList.size());
            
            // 调试：输出前几条数据查看格式
             log.debug("=== 生产环境部门数据前5条样例 ===");
             for (int i = 0; i < Math.min(5, departmentDataList.size()); i++) {
                 DepartmentData data = departmentDataList.get(i);
                 log.debug("数据[{}]: 一级部门编码=[{}], 一级部门名称=[{}], 二级部门编码=[{}], 二级部门名称=[{}]", 
                     i + 1, data.getFirstLevelDepartmentCode(), data.getFirstLevelDepartmentName(),
                     data.getSecondLevelDepartmentCode(), data.getSecondLevelDepartmentName());
             }
            
            // 构建部门数据的Set集合用于快速查找
             Set<String> firstLevelDepartmentCodes = new HashSet<>();
             Set<String> firstLevelDepartmentNames = new HashSet<>();
             Set<String> secondLevelDepartmentCodes = new HashSet<>();
             Set<String> secondLevelDepartmentNames = new HashSet<>();
             
             // 构建编码与名称的映射关系
             Map<String, String> firstLevelCodeToNameMap = new HashMap<>();
             Map<String, String> secondLevelCodeToNameMap = new HashMap<>();
             
             for (DepartmentData departmentData : departmentDataList) {
                 // 处理一级部门数据
                 if (StringUtils.hasText(departmentData.getFirstLevelDepartmentCode())) {
                     String code = departmentData.getFirstLevelDepartmentCode().trim();
                     firstLevelDepartmentCodes.add(code);
                     if (StringUtils.hasText(departmentData.getFirstLevelDepartmentName())) {
                         firstLevelCodeToNameMap.put(code, departmentData.getFirstLevelDepartmentName().trim());
                     }
                 }
                 if (StringUtils.hasText(departmentData.getFirstLevelDepartmentName())) {
                     firstLevelDepartmentNames.add(departmentData.getFirstLevelDepartmentName().trim());
                 }
                 
                 // 处理二级部门数据
                 if (StringUtils.hasText(departmentData.getSecondLevelDepartmentCode())) {
                     String code = departmentData.getSecondLevelDepartmentCode().trim();
                     secondLevelDepartmentCodes.add(code);
                     if (StringUtils.hasText(departmentData.getSecondLevelDepartmentName())) {
                         secondLevelCodeToNameMap.put(code, departmentData.getSecondLevelDepartmentName().trim());
                     }
                 }
                 if (StringUtils.hasText(departmentData.getSecondLevelDepartmentName())) {
                     secondLevelDepartmentNames.add(departmentData.getSecondLevelDepartmentName().trim());
                 }
             }
            
            // 调试：输出构建的Set集合大小
             log.debug("构建的部门数据集合大小: 一级部门编码={}, 一级部门名称={}, 二级部门编码={}, 二级部门名称={}", 
                 firstLevelDepartmentCodes.size(), firstLevelDepartmentNames.size(),
                 secondLevelDepartmentCodes.size(), secondLevelDepartmentNames.size());
             
             // 调试：输出部分部门数据
             log.debug("一级部门编码前10个: {}", 
                 firstLevelDepartmentCodes.stream().limit(10).collect(Collectors.toList()));
             log.debug("一级部门名称前10个: {}", 
                 firstLevelDepartmentNames.stream().limit(10).collect(Collectors.toList()));
             log.debug("二级部门编码前10个: {}", 
                 secondLevelDepartmentCodes.stream().limit(10).collect(Collectors.toList()));
             log.debug("二级部门名称前10个: {}", 
                 secondLevelDepartmentNames.stream().limit(10).collect(Collectors.toList()));
            
            // 检查processedDataList中的数据
            Set<String> missingDepartmentCodes = new HashSet<>();
            Set<String> missingDepartmentNames = new HashSet<>();
            Set<String> missingSecondLevelDepartmentCodes = new HashSet<>();
            Set<String> missingSecondLevelDepartmentNames = new HashSet<>();
            Set<String> inconsistentDepartmentMappings = new HashSet<>();
            Set<String> inconsistentSecondLevelDepartmentMappings = new HashSet<>();
            
            log.debug("开始检查{}条处理后的数据", processedDataList.size());
            
            // 调试：输出前几条待检查的数据
            log.debug("=== 待检查数据前3条样例 ===");
            for (int i = 0; i < Math.min(3, processedDataList.size()); i++) {
                RefundDepartmentConfig config = processedDataList.get(i);
                log.debug("待检查数据[{}]: 部门编码=[{}], 部门名称=[{}], 二级部门编码=[{}], 二级部门名称=[{}]", 
                    i + 1, config.getDepartmentCode(), config.getDepartmentName(), 
                    config.getSecondLevelDepartmentCode(), config.getSecondLevelDepartmentName());
            }
            
            for (RefundDepartmentConfig config : processedDataList) {
                 // 检查一级部门编码
                 if (StringUtils.hasText(config.getDepartmentCode()) && 
                     !firstLevelDepartmentCodes.contains(config.getDepartmentCode().trim())) {
                     missingDepartmentCodes.add(config.getDepartmentCode().trim());
                 }
                 
                 // 检查一级部门名称
                 if (StringUtils.hasText(config.getDepartmentName()) && 
                     !firstLevelDepartmentNames.contains(config.getDepartmentName().trim())) {
                     missingDepartmentNames.add(config.getDepartmentName().trim());
                 }
                 
                 // 检查二级部门编码
                 if (StringUtils.hasText(config.getSecondLevelDepartmentCode())) {
                     String trimmedCode = config.getSecondLevelDepartmentCode().trim();
                     if (!secondLevelDepartmentCodes.contains(trimmedCode)) {
                         missingSecondLevelDepartmentCodes.add(trimmedCode);
                         if (missingSecondLevelDepartmentCodes.size() <= 3) {
                             log.debug("发现缺失的二级部门编码: [{}], 是否在集合中: {}", trimmedCode, secondLevelDepartmentCodes.contains(trimmedCode));
                         }
                     }
                 }
                 
                 // 检查二级部门名称
                 if (StringUtils.hasText(config.getSecondLevelDepartmentName())) {
                     String trimmedName = config.getSecondLevelDepartmentName().trim();
                     if (!secondLevelDepartmentNames.contains(trimmedName)) {
                         missingSecondLevelDepartmentNames.add(trimmedName);
                         if (missingSecondLevelDepartmentNames.size() <= 3) {
                             log.debug("发现缺失的二级部门名称: [{}], 是否在集合中: {}", trimmedName, secondLevelDepartmentNames.contains(trimmedName));
                         }
                     }
                 }
                 
                 // 检查一级部门编码与名称的一致性
                 if (StringUtils.hasText(config.getDepartmentCode()) && StringUtils.hasText(config.getDepartmentName())) {
                     String code = config.getDepartmentCode().trim();
                     String name = config.getDepartmentName().trim();
                     String expectedName = firstLevelCodeToNameMap.get(code);
                     if (expectedName != null && !expectedName.equals(name)) {
                         inconsistentDepartmentMappings.add(String.format("编码[%s]对应名称应为[%s]，实际为[%s]", code, expectedName, name));
                     }
                 }
                 
                 // 检查二级部门编码与名称的一致性
                 if (StringUtils.hasText(config.getSecondLevelDepartmentCode()) && StringUtils.hasText(config.getSecondLevelDepartmentName())) {
                     String code = config.getSecondLevelDepartmentCode().trim();
                     String name = config.getSecondLevelDepartmentName().trim();
                     String expectedName = secondLevelCodeToNameMap.get(code);
                     if (expectedName != null && !expectedName.equals(name)) {
                         inconsistentSecondLevelDepartmentMappings.add(String.format("编码[%s]对应名称应为[%s]，实际为[%s]", code, expectedName, name));
                     }
                 }
             }
            
            // 输出验证结果
            log.info("=== 部门数据验证结果 ===");
            
            // 存在性检查结果
            log.info("缺失的部门编码数量: {}", missingDepartmentCodes.size());
            if (!missingDepartmentCodes.isEmpty()) {
                log.warn("缺失的部门编码: {}", missingDepartmentCodes);
            }
            
            log.info("缺失的部门名称数量: {}", missingDepartmentNames.size());
            if (!missingDepartmentNames.isEmpty()) {
                log.warn("缺失的部门名称: {}", missingDepartmentNames);
            }
            
            log.info("缺失的二级部门编码数量: {}", missingSecondLevelDepartmentCodes.size());
            if (!missingSecondLevelDepartmentCodes.isEmpty()) {
                log.warn("缺失的二级部门编码: {}", missingSecondLevelDepartmentCodes);
            }
            
            log.info("缺失的二级部门名称数量: {}", missingSecondLevelDepartmentNames.size());
            if (!missingSecondLevelDepartmentNames.isEmpty()) {
                log.warn("缺失的二级部门名称: {}", missingSecondLevelDepartmentNames);
            }
            
            // 一致性检查结果
            log.info("部门编码与名称不一致的数量: {}", inconsistentDepartmentMappings.size());
            if (!inconsistentDepartmentMappings.isEmpty()) {
                log.warn("部门编码与名称不一致的项: {}", inconsistentDepartmentMappings);
            }
            
            log.info("二级部门编码与名称不一致的数量: {}", inconsistentSecondLevelDepartmentMappings.size());
            if (!inconsistentSecondLevelDepartmentMappings.isEmpty()) {
                log.warn("二级部门编码与名称不一致的项: {}", inconsistentSecondLevelDepartmentMappings);
            }
            
            // 总结
            int totalMissing = missingDepartmentCodes.size() + missingDepartmentNames.size() + 
                              missingSecondLevelDepartmentCodes.size() + missingSecondLevelDepartmentNames.size();
            int totalInconsistent = inconsistentDepartmentMappings.size() + inconsistentSecondLevelDepartmentMappings.size();
            
            if (totalMissing == 0 && totalInconsistent == 0) {
                log.info("✅ 部门数据验证通过，所有数据都存在且一致");
            } else {
                log.warn("❌ 部门数据验证失败，发现{}个缺失项和{}个不一致项", totalMissing, totalInconsistent);
            }
            
        } catch (Exception e) {
             log.error("验证部门数据时发生错误: {}", e.getMessage(), e);
         }
     }
     
     /**
      * 生成INSERT语句
      */
     private void generateInsertStatements(List<RefundDepartmentConfig> processedDataList) {
         try {
             log.info("开始生成INSERT语句...");
             
             StringBuilder sqlBuilder = new StringBuilder();
             int rowId = 401;
             for (RefundDepartmentConfig config : processedDataList) {
                 // 转换deliveryType：直送转为2，非直送转为0
                 int deliveryTypeValue = 0;
                 if (StringUtils.hasText(config.getDeliveryType())) {
                     String deliveryType = config.getDeliveryType().trim();
                     if ("直送".equals(deliveryType)) {
                         deliveryTypeValue = 2;
                     } else if ("非直送".equals(deliveryType)) {
                         deliveryTypeValue = 0;
                     }
                 }
                 
                 // 转换productType：委外转为1,工厂转为2,物流品转为3
                 int productTypeValue = 3;
                 if (StringUtils.hasText(config.getProductType())) {
                     String productType = config.getProductType().trim();
                     if ("委外".equals(productType)) {
                         productTypeValue = 1;
                     } else if ("工厂".equals(productType)) {
                         productTypeValue = 2;
                     }
                 }

                 // 转换bigManagementClassifyFlag：包含为1,不包含为2
                 int bigManagementClassifyFlagValue = 0;
                 if (StringUtils.hasText(config.getBigManagementClassifyFlag())) {
                     String bigManagementClassifyFlag = config.getBigManagementClassifyFlag().trim();
                     if ("包含".equals(bigManagementClassifyFlag)) {
                         bigManagementClassifyFlagValue = 1;
                     } else if ("不包含".equals(bigManagementClassifyFlag)) {
                         bigManagementClassifyFlagValue = 2;
                     }
                 }
                 // 构建INSERT语句
                 String insertSql = String.format(
                     "INSERT INTO `refund_department_config`(`id`, `delivery_type`, `product_type`, `first_level_reason_code`, `first_level_reason`, `second_level_reason_code`, `second_level_reason`, `department_code`, `department_name`, `second_level_department_code`, `second_level_department_name`, `shipper_name`, `shipper_code`, `big_management_classify_flag`, `big_management_classify_codes`, `big_management_classify_info`, `delivered_on_time_flag`, `test_report_upload_flag`, `throw_line_flag`) VALUES (%d, %d, %d, '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', '%s', %d, '%s', '%s', %d, %d, %d);",
                     rowId++,
                     deliveryTypeValue,
                     productTypeValue,
                     escapeString(config.getFirstLevelReasonCode()),
                     escapeString(config.getFirstLevelReason()),
                     escapeString(config.getSecondLevelReasonCode()),
                     escapeString(config.getSecondLevelReason()),
                     escapeString(config.getDepartmentCode()),
                     escapeString(config.getDepartmentName()),
                     escapeString(config.getSecondLevelDepartmentCode()),
                     escapeString(config.getSecondLevelDepartmentName()),
                     escapeString("驻蓉单位"),
                     escapeString("RT000001"),
                     bigManagementClassifyFlagValue,
                     escapeString(config.getBigManagementClassifyCodes()),
                     escapeString(config.getBigManagementClassifyInfo()),
                     config.getDeliveredOnTimeFlag() != null ? config.getDeliveredOnTimeFlag() : 0,
                     config.getTestReportUploadFlag() != null ? config.getTestReportUploadFlag() : 0,
                     config.getThrowLineFlag() != null ? config.getThrowLineFlag() : 0
                 );
                 
                 sqlBuilder.append(insertSql).append("\n");
             }
             
             // 输出INSERT语句
             log.info("=== 生成的INSERT语句 ===");
             log.info("\n{}", sqlBuilder.toString());
             log.info("共生成{}条INSERT语句", processedDataList.size());
             
         } catch (Exception e) {
             log.error("生成INSERT语句时发生错误: {}", e.getMessage(), e);
         }
     }
     
     /**
      * 转义字符串中的单引号
      */
     private String escapeString(String str) {
         if (str == null) {
             return "";
         }
         return str.replace("'", "''");
     }
 }