package com.test.service.Opt;

import com.test.model.UserAllocation;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

public class Atsp3Opt {
    /**
     * 3-OPT 主优化算法（数组版）
     * @param path 初始路径数组（会被原地修改）
     * @param distanceMatrix 距离矩阵
     * @return 优化后的路径（与原数组同一引用）
     */
    public static UserAllocation[] OPT3Optimization(UserAllocation[] path, int[][] distanceMatrix) {
        long startTime = System.currentTimeMillis();
        boolean improvement;
        int n = path.length;

        do {
            improvement = false;

            // 三层嵌套循环遍历所有可能的边组合
            for (int i = 1; i < n - 1; i++) {
                for (int j = i + 2; j < n - 1; j++) {
                    // 处理环形索引
                    int maxK = n + 1;
                    for (int k = j + 2; k < maxK; k++) {
                        int actualK = k < n ? k : k % n;

                        // 执行边反转操作并获取距离变化
                        int delta = reverseEdges(path, distanceMatrix, i, j, actualK);

                        if (delta < 0) { // 找到更优解
                            improvement = true;
                        }
                    }
                }
            }

            // 超时检查 (150秒)
            if (System.currentTimeMillis() - startTime > 30_000) {
                break;
            }

        } while (improvement);

        return path;
    }

    /**
     * 边反转操作核心逻辑（数组版）
     * @param path 路径数组（会被原地修改）
     * @param matrix 距离矩阵
     * @param l 第一个断点索引
     * @param m 第二个断点索引
     * @param n 第三个断点索引
     * @return 距离变化量 (负数表示改进)
     */
    private static int reverseEdges(UserAllocation[] path, int[][] matrix, int l, int m, int n) {
        // 边界检查
        if (l >= m || m >= n || l >= path.length || m >= path.length || n >= path.length) {
            return 0;
        }

        // 原始距离计算
        int a = path[l-1].getAreaInnerId();
        int b = path[l].getAreaInnerId();
        int c = path[m-1].getAreaInnerId();
        int d = path[m].getAreaInnerId();
        int e = path[n-1].getAreaInnerId();
        int f = path[n % path.length].getAreaInnerId();

        int dist1 = matrix[a][b] + matrix[c][d] + matrix[e][f];

        // 备选方案距离计算
        int dist2 = matrix[a][c] + matrix[b][d] + matrix[e][f];
        int dist3 = matrix[a][b] + matrix[c][e] + matrix[d][f];
        int dist4 = matrix[a][d] + matrix[e][b] + matrix[c][f];
        int dist5 = matrix[f][b] + matrix[c][d] + matrix[e][a];

        // 寻找最大改进
        int bestDelta = 0;
        int minDist = dist1;

        if (dist2 < minDist) {
            minDist = dist2;
            bestDelta = dist2 - dist1;
            reverseArraySegment(path, l, m);
        }
        if (dist3 < minDist) {
            minDist = dist3;
            bestDelta = dist3 - dist1;
            reverseArraySegment(path, m, n);
        }
        if (dist4 < minDist) {
            minDist = dist4;
            bestDelta = dist4 - dist1;
            reverseArraySegment(path, l, n);
        }
        if (dist5 < minDist) {
            minDist = dist5;
            bestDelta = dist5 - dist1;
            reverseArraySegment(path, l, n);
        }

        return bestDelta;
    }

    /**
     * 反转数组段的工具方法
     * @param arr 目标数组
     * @param start 起始索引（包含）
     * @param end 结束索引（包含）
     */
    private static void reverseArraySegment(UserAllocation[] arr, int start, int end) {
        if (start >= end) return;
        int len = end - start + 1;
        for (int i = 0; i < len / 2; i++) {
            int left = start + i;
            int right = end - i;
            UserAllocation temp = arr[left];
            arr[left] = arr[right];
            arr[right] = temp;
        }
    }


}
