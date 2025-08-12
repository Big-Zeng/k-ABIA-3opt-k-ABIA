package com.test.service.LKH;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @Author zxf
 * @Date 2025/7/29 16:24
 */


public class TSPSolver {
    // 参数配置
    private static final int MAX_ITERATIONS = 1000;
    private static final int RESTARTS = 5;
    public static final double NEGATIVE_GAIN_THRESHOLD = 0.15;

    private double[][] distanceMatrix;
    private List<Integer> cities;
    private List<Integer> bestPath;
    private double bestCost;

    public TSPSolver(double[][] distanceMatrix, List<Integer> cities) {
        this.distanceMatrix = distanceMatrix;
        this.cities = cities;
        this.bestPath = new ArrayList<>();
        this.bestCost = Double.MAX_VALUE;
    }

    public void solve() {
        long startTime = System.currentTimeMillis();

        for (int restart = 0; restart < RESTARTS; restart++) {
            Tour currentTour = new Tour(distanceMatrix, cities);
            currentTour.randomTour();

            boolean improved;
            for (int iter = 0; iter < MAX_ITERATIONS; iter++) {
                List<Integer> candidates = CandidateList.generate(
                        currentTour.getLastCityIndex(),
                        cities.size(),
                        distanceMatrix
                );
                improved = currentTour.threeOptWithNegativeGain(candidates);
                if (!improved) break;
            }

            if (currentTour.getCost() < bestCost) {
                bestCost = currentTour.getCost();
                bestPath = new ArrayList<>(currentTour.getPath());
            }
        }

        long endTime = System.currentTimeMillis();
        System.out.println("最佳路径成本: " + bestCost);
        System.out.println("耗时: " + (endTime - startTime) + "ms");
        System.out.println("最佳路径: " + bestPath);
    }

    public static void start(int[][] dis) {
        double[][] distanceMatrix = new double[dis.length][dis.length];
        for (int i = 0; i < dis.length; i++) {
            for (int j = 0; j < dis.length; j++) {
                distanceMatrix[i][j] = dis[i][j];
            }
        }

        List<Integer> cities = new ArrayList<>();
        for (int i = 0; i < dis.length; i++) {
            cities.add(i);
        }

        TSPSolver solver = new TSPSolver(distanceMatrix, cities);
        solver.solve();
    }

}