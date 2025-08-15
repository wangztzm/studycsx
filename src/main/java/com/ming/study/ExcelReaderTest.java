package com.ming.study;

import com.ming.study.entity.RefundDepartmentConfig;
import com.ming.study.service.DeptConfigExcelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Excel读取测试类
 * 实现CommandLineRunner接口，在应用启动时自动执行
 */
@Component
@Slf4j
public class ExcelReaderTest implements CommandLineRunner {

    @Autowired
    private DeptConfigExcelService deptConfigExcelService;

    @Override
    public void run(String... args) throws Exception {
        // 如果启动参数包含 --test-excel，则执行Excel读取测试
        boolean shouldTest = false;
        for (String arg : args) {
            if ("--test-excel".equals(arg)) {
                shouldTest = true;
                break;
            }
        }
        
        if (shouldTest) {
            testExcelReading();
        }
    }

    /**
     * 测试Excel读取功能
     */
    private void testExcelReading() {
        String filePath = "D:\\testdata\\dept\\退货判责部门配置例子-202508-01-使用-01.xlsx";
        
        log.info("开始测试Excel文件读取...");
        log.info("文件路径: {}", filePath);
        
        try {
            // 测试基于现有ExcelProperty注解的读取
            log.info("=== 测试现有ExcelProperty注解读取 ===");
            List<RefundDepartmentConfig> existingAnnotationResult = deptConfigExcelService.readExcelWithExistingAnnotations(filePath);
            log.info("现有ExcelProperty注解读取结果 - 总配置对象数: {}", existingAnnotationResult.size());
            
            // 打印前3个配置对象作为示例
            for (int i = 0; i < Math.min(3, existingAnnotationResult.size()); i++) {
                RefundDepartmentConfig config = existingAnnotationResult.get(i);
                log.info("现有注解方式配置对象[{}]: 配送方式={}, 商品类型={}, 一级原因={}, 二级原因={}, 部门={}", 
                    i + 1, 
                    config.getDeliveryType(),
                    config.getProductType(),
                    config.getFirstLevelReason(),
                    config.getSecondLevelReason(),
                    config.getDepartmentName());
            }
            
            if (existingAnnotationResult.size() > 3) {
                log.info("... 还有{}个现有注解方式配置对象未显示", existingAnnotationResult.size() - 3);
            }
            
            log.info("=== Excel读取测试完成 ===");
            
        } catch (Exception e) {
            log.error("Excel读取测试失败: {}", e.getMessage(), e);
        }
    }
}