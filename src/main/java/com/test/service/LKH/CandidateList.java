package com.test.service.LKH;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @Author zxf
 * @Date 2025/7/29 16:17
 */
import java.util.*;

class CandidateList {
    static final int MAX_CANDIDATES = 10;

    static List<Integer> generate(int currentCity, int totalCities, double[][] distanceMatrix) {
        List<Integer> candidates = new ArrayList<>();
        Set<Integer> used = new HashSet<>();

        // 70% 最近邻
        for (int i = 0; i < MAX_CANDIDATES * 3 / 4; i++) {
            int nearest = findNearestUnvisited(currentCity, totalCities, distanceMatrix, used);
            if (nearest != -1) candidates.add(nearest);
        }

        // 30% 随机
        for (int i = 0; i < MAX_CANDIDATES * 1 / 4; i++) {
            int idx = (int)(Math.random() * totalCities);
            if (!used.contains(idx)) {
                candidates.add(idx);
                used.add(idx);
            }
        }

        return candidates;
    }

    private static int findNearestUnvisited(int currentCity, int totalCities, double[][] distanceMatrix, Set<Integer> used) {
        int nearest = -1;
        double minDist = Double.MAX_VALUE;

        for (int i = 0; i < totalCities; i++) {
            if (!used.contains(i)) {
                double dist = distanceMatrix[currentCity][i];
                if (dist < minDist) {
                    minDist = dist;
                    nearest = i;
                }
            }
        }

        if (nearest != -1) used.add(nearest);
        return nearest;
    }
}