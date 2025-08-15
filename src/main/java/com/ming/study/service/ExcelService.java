package com.ming.study.service;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelReader;
import com.alibaba.excel.read.metadata.ReadSheet;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ExcelService {

    @Autowired
    private NoModelDataListener noModelDataListener;

    @Autowired
    private NoModelData3Listener noModelData3Listener;

    public void noModelRead() {
        String fileName = "C:\\Users\\YHCSX\\Desktop\\无标题-as单.xlsx";
        // 写法1
        try (ExcelReader excelReader = EasyExcel.read(fileName).build()) {
            // 这里为了简单 所以注册了 同样的head 和Listener 自己使用功能必须不同的Listener
            ReadSheet readSheet1 =
                    EasyExcel.readSheet(0).registerReadListener(noModelData3Listener).build();
//            ReadSheet readSheet2 =
//                    EasyExcel.readSheet(1).registerReadListener(new NoModelDataListener()).build();
//            ReadSheet readSheet3 =
//                    EasyExcel.readSheet(2).registerReadListener(new NoModelDataListener()).build();
//            ReadSheet readSheet4 =
//                    EasyExcel.readSheet(3).registerReadListener(new NoModelDataListener()).build();
//            ReadSheet readSheet5 =
//                    EasyExcel.readSheet(4).registerReadListener(new NoModelDataListener()).build();
//            // 这里注意 一定要把sheet1 sheet2 一起传进去，不然有个问题就是03版的excel 会读取多次，浪费性能
            excelReader.read(readSheet1);
        }
    }
}
