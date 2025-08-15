package com.ming.study.service;

import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Slf4j
public class FileDataDiffService {

    /**
     * 文件中数据差异
     */
    public void fileDataDiff() {
        String fileName = "D://diff/APPLYORDERITEM.txt";
        List<String> orderNoList = new ArrayList<>();
        try (Stream<String> stream = Files.lines(Paths.get(fileName))) {

            List<String> finalOrderNoList = orderNoList;
            stream.forEach(line -> {
                List<String> list = Arrays.asList(line.split(",")).stream().collect(Collectors.toList());
                finalOrderNoList.addAll(list);
            });
            List<List<String>> partition = Lists.partition(finalOrderNoList, 500);
        System.out.println("#########################");
            partition.stream().forEach(subList-> {
                System.out.println(subList.stream().collect(Collectors.joining(",")));
            });
        System.out.println("#########################");
//        System.out.println(finalOrderNoList.stream().collect(Collectors.joining("\",\"")));
        } catch (IOException e) {
            e.printStackTrace();
        }
        String fileNameSap = "D://diff/SAPCOST.txt";
        Set<String> orderNoSapList = new HashSet<>();
        try (Stream<String> stream = Files.lines(Paths.get(fileNameSap))) {

            Set<String> finalOrderNoSapList = orderNoSapList;
            stream.forEach(line -> {
                List<String> list = Arrays.asList(line.split(",")).stream().collect(Collectors.toList());
                finalOrderNoSapList.addAll(list);
            });

        } catch (IOException e) {
            e.printStackTrace();
        }
//        System.out.println(orderNoList.stream().collect(Collectors.joining(",")));
//        List<String> orderNoList2 = orderNoList.stream().filter(orderNo -> !orderNoSapList.contains(orderNo)).collect(Collectors.toList());
//        orderNoList2.forEach(item -> {
//            System.out.println(item);
//        });
//        System.out.println("$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$");
//        List<String> orderNoList3 = orderNoList.stream().filter(orderNo -> !orderNoSapList.contains(orderNo)).collect(Collectors.toList());
//        orderNoList3.forEach(item -> {
//            System.out.println(item);
//        });
//        System.out.println(orderNoList.size());

//        //Get the file reference
//        Path path = Paths.get("D://output.txt");
//
////Use try-with-resource to get auto-closeable writer instance
//        try (BufferedWriter writer = Files.newBufferedWriter(path))
//        {
//            orderNoList.forEach(item-> {
//                try {
//                    writer.write(item);
//                    writer.write("\r\n");
//                } catch (IOException e) {
//                    e.printStackTrace();
//                }
//            });
//        }


//        String fileNameC = "D://ccc.txt";
//        Set<String> orderNoListC = new HashSet<>();
//        try (Stream<String> stream = Files.lines(Paths.get(fileNameC))) {
//
//            stream.forEach(line -> {
//                List<String> list = Arrays.asList(line.split(","));
////                List<String> list = Arrays.asList(line.split(",")).stream().filter(item -> {
////                    return item.startsWith("40") || item.startsWith("46");
////                }).collect(Collectors.toList());
//                orderNoListC.addAll(list);
//            });
//
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//        System.out.println(orderNoListC.stream().collect(Collectors.joining(",")));
//        System.out.println(orderNoListC.size());
//        System.out.println("AAAAAAAAAAAAAAAAAAA");
//        List<String> minus = orderNoList.stream().filter(item -> !orderNoListC.contains(item)).collect(Collectors.toList());
//        minus.forEach(item -> {
//            System.out.println(item);
//        });
    }

}
