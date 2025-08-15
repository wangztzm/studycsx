package com.ming.study.service;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.enums.CellExtraTypeEnum;
import com.ming.study.entity.RefundDepartmentConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;

/**
 * 退货判责部门配置Excel读取服务
 */
@Service
@Slf4j
public class DeptConfigExcelService {

    /**
     * 使用现有ExcelProperty注解定义读取Excel文件（严格按照注解index顺序）
     * @param filePath Excel文件路径
     * @return RefundDepartmentConfig对象列表
     */
    public List<RefundDepartmentConfig> readExcelWithExistingAnnotations(String filePath) {
        List<RefundDepartmentConfig> resultList = new ArrayList<>();
        
        try {
            // 使用EasyExcel直接读取到RefundDepartmentConfig对象，严格按照现有注解定义
            List<RefundDepartmentConfig> rawList = EasyExcel.read(filePath)
                    .head(RefundDepartmentConfig.class)
                    .extraRead(CellExtraTypeEnum.MERGE) // 读取合并单元格信息
                    .sheet()
                    .doReadSync();
            
            // 后处理：转换字符串字段到数值字段，并处理斜杠分割
            for (RefundDepartmentConfig config : rawList) {
                List<RefundDepartmentConfig> processedConfigs = processConfigWithExistingAnnotations(config);
                resultList.addAll(processedConfigs);
            }
            
            log.info("Excel文件读取完成（使用现有注解），共解析{}条原始数据，生成{}条配置数据", rawList.size(), resultList.size());
        } catch (Exception e) {
            log.error("读取Excel文件失败: {}", e.getMessage(), e);
            throw new RuntimeException("读取Excel文件失败", e);
        }
        
        return resultList;
    }

    /**
     * 处理配置对象的类型转换和斜杠分割（基于现有注解定义）
     * @param config 原始配置对象
     * @return 处理后的配置对象列表
     */
    private List<RefundDepartmentConfig> processConfigWithExistingAnnotations(RefundDepartmentConfig config) {
        List<RefundDepartmentConfig> resultList = new ArrayList<>();
        
        // 解析配送方式（支持斜杠分割）- 现在deliveryType是字符串类型
        List<String> deliveryTypes = parseStringValues(config.getDeliveryType());
        
        // 解析商品类型（支持斜杠分割）- 现在productType是字符串类型
        List<String> productTypes = parseStringValues(config.getProductType());
        
        // 生成所有组合
        for (String deliveryType : deliveryTypes) {
            for (String productType : productTypes) {
                RefundDepartmentConfig newConfig = copyConfigForExistingAnnotations(config);
                newConfig.setDeliveryType(deliveryType);
                newConfig.setProductType(productType);
                resultList.add(newConfig);
            }
        }
        
        return resultList;
    }

    /**
     * 解析字符串值（支持斜杠分割）
     */
    private List<String> parseStringValues(String value) {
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
     * 复制配置对象（用于现有注解方式）
     */
    private RefundDepartmentConfig copyConfigForExistingAnnotations(RefundDepartmentConfig source) {
        RefundDepartmentConfig target = new RefundDepartmentConfig();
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
}