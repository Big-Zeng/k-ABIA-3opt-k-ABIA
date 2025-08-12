package com.test.service.Opt;

import com.test.model.UserAllocation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @Author zxf
 * @Date 2025/3/5 10:43
 */
public class ATSP3optForABIA {





    public static UserAllocation[] OPT3Optimization(UserAllocation[] path, int[][] distanceMatrix) {
        if (path.length < 4) return path; // 至少需要4个节点形成环

        UserAllocation[] bestPath = Arrays.copyOf(path, path.length);
       // boolean improvement = true;
        int bestCost = calculateTotalCost(bestPath, distanceMatrix);

        for (int i = 0; i < path.length - 3; i += 2) {
            for (int j = i + 2; j < path.length - 1; j++) {
                for (int k = j + 2; k < path.length; k++) {
                    // 生成所有合法重连路径
                    List<UserAllocation[]> candidates = generateCandidates(bestPath, i, j, k);

                    for (UserAllocation[] candidate : candidates) {
                        //int currentCost = calculateTotalCost(bestPath, distanceMatrix);
                        int newCost = calculateTotalCost(candidate, distanceMatrix);


                        if (newCost < bestCost) {
                            bestPath = Arrays.copyOf(candidate, candidate.length);
                            bestCost = newCost;
                            //    improvement = true;
                        }
                    }
                }
            }
        }
        return bestPath;
    }

    public static List<UserAllocation[]> generateCandidates(UserAllocation[] path, int i, int j, int k) {
        List<UserAllocation[]> candidates = new ArrayList<>();

        // 原始路径分段
        UserAllocation[] seg1 = Arrays.copyOfRange(path, 0, i + 1);
        UserAllocation[] seg2 = Arrays.copyOfRange(path, i + 1, j + 1);
        UserAllocation[] seg3 = Arrays.copyOfRange(path, j + 1, k + 1);
        UserAllocation[] seg4 = Arrays.copyOfRange(path, k + 1, path.length);

        // 合法重组方式1：交换seg2和seg3
        candidates.add(combineSegments(seg1, seg3, seg2, seg4));


        // 合法重组方式3：交换seg1和seg2
        candidates.add(combineSegments(seg2, seg1, seg3, seg4));

        // 合法重组方式4：交换seg3和seg4
        candidates.add(combineSegments(seg1, seg4, seg3, seg2));

        return candidates;
    }

    private static UserAllocation[] combineSegments(UserAllocation[]... segments) {
        List<UserAllocation> combined = new ArrayList<>();
        for (UserAllocation[] segment : segments) {
            for (UserAllocation node : segment) {
                combined.add(node);
            }
        }
        return combined.toArray(new UserAllocation[0]);
    }

    private static int calculateTotalCost(UserAllocation[] path, int[][] distanceMatrix) {
        int cost = 0;
        for (int i = 0; i < path.length; i++) {
            int from = path[i].getAreaInnerId();
            int to = path[(i + 1) % path.length].getAreaInnerId();
            cost += distanceMatrix[from][to];
        }
        return cost;
    }

    // UserAllocation类定义示例

}
