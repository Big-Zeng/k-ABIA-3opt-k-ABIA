package com.test.service;

/**
 * @Author zxf
 * @Date 2025/7/29 13:06
 */
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class LKH3OptSolver {
    // 算法核心参数配置
    private static final int CANDIDATE_SET_SIZE = 20; // 近邻候选集大小[1,2](@ref)
    private static final int MAX_NEIGHBORS = 5;       // 随机候选边数量[2](@ref)
    private static final int MAX_TRIALS = 10000;      // 最大非改进迭代次数[6](@ref)
    private static final double NEGATIVE_GAIN_THRESHOLD = -0.01; // 负增益松弛阈值[2](@ref)

    private double[][] distMatrix;     // 距离矩阵
    private int[] bestTour;            // 最优路径
    private double bestTourLength;     // 最优路径长度
    private int n;                     // 城市数量

    // 候选集结构: 每个城市的最近邻列表
    private List<List<Integer>> candidateSets;

    public LKH3OptSolver(double[][] distMatrix) {
        this.distMatrix = distMatrix;
        this.n = distMatrix.length;
        this.candidateSets = new ArrayList<>(n);
        initializeCandidateSets();
    }

    // 初始化混合候选集（最近邻 + 随机边）
    private void initializeCandidateSets() {
        for (int i = 0; i < n; i++) {
            // 1. 生成最近邻候选集
            List<Integer> neighbors = new ArrayList<>();
            for (int j = 0; j < n; j++) {
                if (i != j) neighbors.add(j);
            }
            final int iFinal = i;
            neighbors.sort(Comparator.comparingDouble(a -> distMatrix[iFinal][a]));

            // 2. 混合策略：取前CANDIDATE_SET_SIZE个最近邻
            List<Integer> candidateSet = new ArrayList<>(
                    neighbors.subList(0, Math.min(CANDIDATE_SET_SIZE, neighbors.size()))
            );

            // 3. 添加随机边（避免局部最优）[2](@ref)
            Random rand = ThreadLocalRandom.current();
            for (int k = 0; k < MAX_NEIGHBORS; k++) {
                int randomCity = rand.nextInt(n);
                if (!candidateSet.contains(randomCity)) {
                    candidateSet.add(randomCity);
                }
            }
            candidateSets.add(candidateSet);
        }
    }

    // 核心3-opt优化（含负增益松弛准则）
    public void optimizeTour(int[] tour) {
        boolean improved = true;
        int trialCount = 0;

        while (improved && trialCount++ < MAX_TRIALS) {
            improved = false;
            for (int i = 0; i < n; i++) {
                // 仅检查候选集中的边
                for (int j : candidateSets.get(tour[i])) {
                    for (int k : candidateSets.get(tour[j])) {
                        if (i == j || j == k || i == k) continue;

                        // 计算当前边断开前的增益
                        double gain = calculate3OptGain(tour, i, j, k);

                        // 负增益松弛：允许暂时劣化（模拟退火思想）[2](@ref)
                        if (gain < NEGATIVE_GAIN_THRESHOLD ||
                                (gain < 0 && ThreadLocalRandom.current().nextDouble() < Math.exp(-gain / currentTemperature(trialCount)))) {

                            apply3OptMove(tour, i, j, k);
                            improved = true;
                            if (getTourLength(tour) < bestTourLength) {
                                bestTour = tour.clone();
                                bestTourLength = getTourLength(tour);
                            }
                        }
                    }
                }
            }
        }
    }

    // 计算3-opt操作的增益（增量更新）
    private double calculate3OptGain(int[] tour, int i, int j, int k) {
        int iPrev = (i == 0) ? n - 1 : i - 1;
        int jPrev = (j == 0) ? n - 1 : j - 1;
        int kPrev = (k == 0) ? n - 1 : k - 1;

        double oldDist = distMatrix[tour[iPrev]][tour[i]]
                + distMatrix[tour[jPrev]][tour[j]]
                + distMatrix[tour[kPrev]][tour[k]];

        double newDist = distMatrix[tour[iPrev]][tour[j]]
                + distMatrix[tour[kPrev]][tour[i]]
                + distMatrix[tour[jPrev]][tour[k]];

        return newDist - oldDist; // 负增益表示改进
    }

    // 应用3-opt移动（边重连）
    private void apply3OptMove(int[] tour, int i, int j, int k) {
        // 反转路径段 [i, j) 和 [j, k)
        reverseSubArray(tour, i, j);
        reverseSubArray(tour, j, k);
        reverseSubArray(tour, i, k);
    }

    private void reverseSubArray(int[] arr, int start, int end) {
        while (start < end) {
            int temp = arr[start];
            arr[start] = arr[end];
            arr[end] = temp;
            start++;
            end--;
        }
    }

    // 动态温度函数（模拟退火）[2](@ref)
    private double currentTemperature(int trialCount) {
        return 1000.0 / Math.log(trialCount + 1); // 随迭代次数递减
    }

    // 计算路径总长度
    private double getTourLength(int[] tour) {
        double length = 0;
        for (int i = 0; i < n; i++) {
            int next = (i == n - 1) ? 0 : i + 1;
            length += distMatrix[tour[i]][tour[next]];
        }
        return length;
    }

    // 主求解函数
    public int[] solve() {
        // 1. 生成初始解（最近邻法）
        int[] currentTour = generateNearestNeighborTour();
        bestTour = currentTour.clone();
        bestTourLength = getTourLength(currentTour);

        // 2. 迭代优化
        optimizeTour(currentTour);

        return bestTour;
    }

    // 生成初始路径（最近邻法）
    private int[] generateNearestNeighborTour() {
        int[] tour = new int[n];
        boolean[] visited = new boolean[n];
        tour[0] = 0;
        visited[0] = true;

        for (int i = 1; i < n; i++) {
            int current = tour[i - 1];
            int next = -1;
            double minDist = Double.MAX_VALUE;

            for (int candidate : candidateSets.get(current)) {
                if (!visited[candidate] && distMatrix[current][candidate] < minDist) {
                    minDist = distMatrix[current][candidate];
                    next = candidate;
                }
            }
            tour[i] = next;
            visited[next] = true;
        }
        return tour;
    }

    public static void start(int[][] dis) {
        double[][] distanceMatrix = new double[dis.length][dis.length];
        for (int i = 0; i < dis.length; i++) {
            for (int j = 0; j < dis[i].length; j++) {
                distanceMatrix[i][j] = dis[i][j];
            }
        }
        LKH3OptSolver solver = new LKH3OptSolver(distanceMatrix);
        int[] bestTour = solver.solve();
        System.out.println("Optimal Tour: " + Arrays.toString(bestTour));
        System.out.println("Length: " + solver.getTourLength(bestTour));
    }

    public static void main(String[] args) {
        // 示例距离矩阵（4个城市）
        double[][] distMatrix = {
                {0, 2, 9, 10},
                {2, 0, 6, 4},
                {9, 6, 0, 8},
                {10, 4, 8, 0}
        };

        LKH3OptSolver solver = new LKH3OptSolver(distMatrix);
        int[] bestTour = solver.solve();
        System.out.println("Optimal Tour: " + Arrays.toString(bestTour));
        System.out.println("Length: " + solver.getTourLength(bestTour));
    }
}