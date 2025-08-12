package com.test.service;

import com.test.common.MDSCoordinateCalculator;
import com.test.model.Point;
import com.test.service.ACO.Tsp;
import io.github.lmores.tsplib.TsplibArchive;
import io.github.lmores.tsplib.tsp.TspInstance;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.zip.GZIPInputStream;

import static com.test.service.ACO.InOut.read_etsp;
import static org.apache.ibatis.ognl.OgnlRuntime.getBaseName;

/**
 * @Author zxf
 * @Date 2025/3/4 15:02
 */
public class InputTspDataLocation {
    private static final String INPUT_DIR = "D:/科研/Yonggo/算法/ABIA/augular-bisector-experiment/data/TSP/large";
    private static final boolean GENERATE_XY_IF_MISSING = true; // 是否自动生成坐标
    public static void main(String[] args) {
        try {
            TspInstance instance = TsplibArchive.loadTspInstance("a280.tsp");
            System.out.println(instance.name());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


        processAllFiles(INPUT_DIR);

    }


    private static void processAllFiles(String rootDir) {
        try {
            Files.walk(Paths.get(rootDir))
                    .filter(Files::isRegularFile)
                    .filter(p -> isTargetFile(p))
                    .forEach(p -> {
                        if (p.toString().endsWith(".gz")) {
                            processGZFile(p);
                        } else {
                            processTSPFile(p);
                        }
                    });
        } catch (IOException e) {
            System.err.println("目录遍历错误: " + e.getMessage());
        }
    }

    private static boolean isTargetFile(Path path) {
        String filename = path.toString();
        return filename.endsWith(".tsp") || filename.endsWith(".gz");
    }

    private static void processGZFile(Path gzPath) {
        try {
            // 生成解压目录路径
            String gzFileName = gzPath.getFileName().toString();
            String baseName = gzFileName.replace(".gz", "").replace(".tsp", "");
            Path outputDir = gzPath.getParent().resolve(baseName);

            // 创建目标目录
            if (!Files.exists(outputDir)) {
                Files.createDirectories(outputDir);
                System.out.println("创建目录: " + outputDir);
            }

            // 解压文件路径
            Path tspPath = outputDir.resolve(baseName + ".tsp");
            if (!Files.exists(tspPath)) {
                decompressGZ(gzPath, tspPath);
                System.out.println("解压文件至: " + tspPath);
            }

            // 处理解压后的TSP文件
            processTSPFile(tspPath);
        } catch (IOException e) {
            System.err.println("处理压缩文件失败: " + gzPath + " - " + e.getMessage());
        }
    }

    private static void decompressGZ(Path source, Path target) throws IOException {
        try (GZIPInputStream gis = new GZIPInputStream(Files.newInputStream(source));
             BufferedOutputStream bos = new BufferedOutputStream(Files.newOutputStream(target))) {
            byte[] buffer = new byte[1024];
            int len;
            while ((len = gis.read(buffer)) > 0) {
                bos.write(buffer, 0, len);
            }
        }
    }


    private static void processTSPFile(Path tspPath) {

        try {
            // 初始化TSP问题实例
            Tsp.instance = new Tsp.problem();
            Tsp.instance.nodeptr = read_etsp(tspPath.toString());

            // 计算距离矩阵
            int[][] distanceMatrix = Tsp.compute_distances();
            //把tsppath的路径去掉.tsp
            String writePath = tspPath.toString().replace(".tsp", "");

            //判断如果有坐标数据就不写入
            if (!Files.exists(Paths.get(writePath + "_d.txt"))) {
                writeMatrix(writePath, distanceMatrix, "_d.txt");
            }

            if (!Files.exists(Paths.get(writePath + "_xy.txt"))) {
                // 处理坐标数据
                if (hasCoordinates(tspPath)) {
                    double[][] pointCoordinates = new double[Tsp.instance.nodeptr.length][2];
                    int i = 0;
                    for (Point point : Tsp.instance.nodeptr) {
                        pointCoordinates[i][0] = point.x;
                        pointCoordinates[i][1] = point.y;
                        i++;
                    }
                    writeCoordinates(writePath, pointCoordinates);
                } else if (GENERATE_XY_IF_MISSING) {
                    double[][] coordinates = generateCoordinates(distanceMatrix);
                    writeCoordinates(writePath, coordinates);
                }
            }

        } catch (Exception e) {
            System.err.println("处理文件失败: " + tspPath + " - " + e.getMessage());
        }

    }

    // 写入坐标文件（二维/三维）
    private static void writeCoordinates(String tspPath, double[][] coordinates) throws IOException {
        String filename = tspPath + "_xy.txt";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            for (double[] point : coordinates) {
                String line  = point[0] + " " + point[1];
                writer.write(line); // 保持6位小数精度
                writer.newLine();
            }
        }
    }

    // 写入矩阵文件（兼容整数和浮点数）
    private static void writeMatrix(String tspPath, int[][] matrix, String suffix) throws IOException {
        String filename = tspPath + suffix;
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            for (int[] row : matrix) {
                for (int val : row) {
                    writer.write(val + " "); // 对齐数据
                }
                writer.newLine();
            }
        }
    }

    // 检查文件是否包含坐标数据
    private static boolean hasCoordinates(Path tspPath) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(tspPath)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains("NODE_COORD_SECTION")) {
                    return true;
                }
            }
        }
        return false;
    }

    // 从距离矩阵生成坐标（使用MDS算法）
    private static double[][] generateCoordinates(int[][] distanceMatrix) {
        // 此处需实现MDS算法，以下是伪代码示例

      //  double[][] coordinates = MDSCoordinateCalculator.computeCoordinates(distanceMatrix, 2);
//        return coordinates;
        return new double[distanceMatrix.length][2]; // 示例返回
    }
}
