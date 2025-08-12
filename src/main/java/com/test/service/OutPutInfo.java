package com.test.service;

import io.github.lmores.tsplib.TsplibArchive;
import io.github.lmores.tsplib.atsp.AtspInstance;
import io.github.lmores.tsplib.tsp.TspInstance;
import lombok.SneakyThrows;

import java.io.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @Author zxf
 * @Date 2025/3/16 15:38
 */
public class OutPutInfo {
    // 配置路径（根据实际情况修改）
    static final String RESULT_DIR = "output";
    static final String[] ALGORITHMS = {"ABIA_import", "GA", "ABIA_import_no_3opt", "ABIA"};
    //static final String[] INSTANCES = {"a280.tsp"};

    // 实例列表与已知最优解
    static final String[] INSTANCES = ExperimentalVersion2.map.keySet().toArray(new String[0]);

    public static void main(String[] args) {
        List<String[]> report = new ArrayList<>();
        report.add(createEnhancedHeader());

        for (String instance : INSTANCES) {
            String[] row = new String[3 + ALGORITHMS.length * 3]; // 实例名+节点数+(算法指标*算法数量)
            Arrays.fill(row, "N/A");

            try {
                // 设置基础信息
                row[0] = instance;
                row[1] = String.valueOf(parseDimension(instance));
                Integer optimal = ExperimentalVersion2.map.get(instance);
                row[2] = optimal != null ? optimal.toString() : "N/A";

                // 收集算法指标
                int colIndex = 3;
                for (String algo : ALGORITHMS) {
                    File resultFile = new File(RESULT_DIR, algo + instance + ".txt");
                    if (resultFile.exists()) {
                        AlgorithmMetrics metrics = parseMetrics(resultFile);
                        row[colIndex++] = metrics.time;
                        row[colIndex++] = metrics.bestDeviation;
                        row[colIndex++] = metrics.avgDeviation;
                    } else {
                        colIndex += 2;
                    }
                }
            } catch (Exception e) {
                System.err.println("处理失败: " + instance);
            }
            report.add(row);
        }

        writeCSV(report, "enhanced_report_atsp.csv");
    }

    // 解析算法指标
    private static AlgorithmMetrics parseMetrics(File file) {
        AlgorithmMetrics metrics = new AlgorithmMetrics();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            br.lines().forEach(line -> {
                if (line.contains("平均用时")) {
                    metrics.time = parseAverageTime(line);
                } else if (line.contains("最短")) {
                    metrics.bestDeviation = parseShortestLength(line);
                } else if (line.contains("平均长度")) {
                    metrics.avgDeviation = parseAverageLength(line);
                }
            });
        } catch (IOException e) {
            System.err.println("文件解析失败: " + file.getName());
        }
        return metrics;
    }


    @SneakyThrows
    private static int parseDimension(String instanceName) {
        // 使用正则表达式匹配DIMENSION信息
        //  Pattern pattern = Pattern.compile("DIMENSION\\s*[:=]\\s*(\\d+)", Pattern.CASE_INSENSITIVE);
        // 支持多种格式：DIMENSION: 64 或 DIMENSION = 64

        if (instanceName.contains("atsp")) {
            AtspInstance atspInstance = TsplibArchive.loadAtspInstance(instanceName);
            return atspInstance.dimension();
        } else {
            TspInstance instance = TsplibArchive.loadTspInstance(instanceName);
            return instance.dimension();
        }
    }


    // 创建增强表头
    private static String[] createEnhancedHeader() {
        List<String> headers = new ArrayList<>();
        headers.add("实例名称");
        headers.add("节点数");
        headers.add("已知最优解");
        for (String algo : ALGORITHMS) {
            headers.add(algo + "_平均用时(ms)");
            headers.add(algo + "_最优解偏差(%)");
            headers.add(algo + "_平均长度偏差(%)");
        }
        return headers.toArray(new String[0]);
    }



    // 解析平均用时，去掉ms单位中的逗号
    public static String parseAverageTime(String input) {
        Pattern pattern = Pattern.compile("平均用时：([\\d,\\.]+)\\(ms\\)");
        Matcher matcher = pattern.matcher(input);
        if (matcher.find()) {
            return matcher.group(1).replace(",", "");
        }
        return "未找到数据";
    }


    // 解析平均长度，捕获括号内包含百分号的部分
    public static String parseAverageLength(String input) {
        Pattern pattern = Pattern.compile("平均长度：([\\d,\\.]+)\\+\\((.*?\\%)\\)");
        Matcher matcher = pattern.matcher(input);
        if (matcher.find()) {
            return matcher.group(2); // 包含百分号，如 "8.07%"
        }
        return "未找到数据";
    }

    // 解析最短长度，捕获括号内包含百分号的部分
    public static String parseShortestLength(String input) {
        Pattern pattern = Pattern.compile("最短([\\d,\\.]+)\\+\\((.*?\\%)\\)");
        Matcher matcher = pattern.matcher(input);
        if (matcher.find()) {
            return matcher.group(2); // 包含百分号，如 "7.57%"
        }
        return "未找到数据";
    }

    // 解析结果文件（优化版）
//    private static Map<String, String> parseResultFile(File file, String instance) {
//        Map<String, String> metrics = new HashMap<>();
//        Integer optimal = ExperimentalVersion2.map.get(instance);
//
//        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
//            br.lines().forEach(line -> {
//                if (line.contains("平均用时")) {
//                    metrics.time = extractTime(line);
//                } else if (line.contains("最短")) {
//                    metrics.bestDeviation = extractBracketedValue(line);
//                } else if (line.contains("平均长度")) {
//                    metrics.avgDeviation = extractBracketedValue(line);
//                }
//            });
//        } catch (IOException e) {
//            System.err.println("读取失败: " + file.getName());
//        }
//        return metrics;
//    }

    // 提取括号内百分比
    private static String extractBracketedValue(String line) {
        // 匹配括号内的百分比偏差，例如：(+7.34%) 捕获 +7.34%
        Matcher matcher = Pattern.compile("\\(([+-]?\\d+\\.\\d+%)\\$").matcher(line);
        return matcher.find() ? matcher.group(1) : "N/A";
    }
    // 提取时间数值
    private static String extractTime(String line) {
        Matcher matcher = Pattern.compile("\\d+[.,]?\\d*").matcher(line);
        return matcher.find() ? matcher.group().replace(",", "") : "N/A";
    }

    // 算法指标存储类
    static class AlgorithmMetrics {
        String time = "N/A";
        String bestDeviation = "N/A";
        String avgDeviation = "N/A";
    }

    // CSV写入方法
    private static void writeCSV(List<String[]> data, String filename) {
        try (FileWriter writer = new FileWriter(filename)) {
            // 添加BOM头解决中文乱码
            writer.write("\uFEFF");
            for (String[] row : data) {
                writer.write(String.join(",", row) + "\n");
            }
            System.out.println("报告生成成功: " + new File(filename).getAbsolutePath());
        } catch (IOException e) {
            System.err.println("CSV写入失败");
            e.printStackTrace();
        }
    }

}
