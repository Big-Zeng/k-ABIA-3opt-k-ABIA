package com.test.service.ACO1.MMAS;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
/**
 * @Author zxf
 * @Date 2025/7/29 10:28
 */
public class MMAS_TSP_Solver {
    // --- 算法参数 ---
    private final double alpha = 1.0;  // 信息素重要性因子
    private final double beta = 3.0;   // 启发式信息重要性因子 [[36]]
    private final double rho = 0.2;    // 信息素挥发率 [[30]]
    private final double q = 100.0;    // 信息素强度
    private final int antCount;       // 蚂蚁数量
    private final int maxIterations;  // 最大迭代次数
    private final int candidateListSize; // 候选列表大小 [[326]]

    // --- 数据结构 ---
    private final List<City> cities;
    private final int numCities;
    public final double[][] distanceMatrix;
    private final double[][] pheromoneMatrix;
    private final int[][] candidateLists;

    // --- 全局最优解 ---
    private List<Integer> bestTour;
    private double bestTourLength = Double.MAX_VALUE;

    private final Random random = new Random();

    public MMAS_TSP_Solver(List<City> cities, int antCount, int maxIterations, int candidateListSize) {
        this.cities = cities;
        this.numCities = cities.size();
        this.antCount = antCount;
        this.maxIterations = maxIterations;
        this.candidateListSize = Math.min(candidateListSize, numCities - 1);

        this.distanceMatrix = new double[numCities][numCities];
        this.pheromoneMatrix = new double[numCities][numCities];
        this.candidateLists = new int[numCities][this.candidateListSize];
    }

    /**
     * 初始化：计算距离矩阵、候选列表、初始化信息素
     */
    private void init() {
        // 1. 计算距离矩阵和候选列表
        for (int i = 0; i < numCities; i++) {
            List<Integer> neighbors = new ArrayList<>();
            for (int j = 0; j < numCities; j++) {
                if (i == j) {
                    distanceMatrix[i][j] = 0;
                } else {
                    distanceMatrix[i][j] = cities.get(i).distanceTo(cities.get(j));
                    neighbors.add(j);
                }
            }
            // 根据距离排序，构建候选列表
            final int finalI = i;
            neighbors.sort(Comparator.comparingDouble(j -> distanceMatrix[finalI][j]));
            for (int k = 0; k < this.candidateListSize; k++) {
                candidateLists[i][k] = neighbors.get(k);
            }
        }

        // 2. 初始化信息素 (MMAS策略)
        // 初始信息素值设置为一个较高值，鼓励探索 [[86]]
        double initialPheromone = 1.0 / (numCities * new Ant(numCities, this).buildGreedyTour(distanceMatrix)); // 用贪心算法估计一个初始路径长度
        for (int i = 0; i < numCities; i++) {
            for (int j = 0; j < numCities; j++) {
                pheromoneMatrix[i][j] = initialPheromone;
            }
        }
    }

    /**
     * 启动求解过程
     */
    public void solve() {
        init();
        System.out.println("Initialization complete. Starting optimization...");
        System.out.println("Parameters: alpha=" + alpha + ", beta=" + beta + ", rho=" + rho);
        System.out.println("Ants: " + antCount + ", Iterations: " + maxIterations + ", Candidate List Size: " + candidateListSize);
        System.out.println("---------------------------------------------------------");

        Ant[] ants = new Ant[antCount];
        for (int i = 0; i < antCount; i++) {
            ants[i] = new Ant(numCities, this);
        }

        for (int iter = 1; iter <= maxIterations; iter++) {
            // 1. 所有蚂蚁构建路径
            for (Ant ant : ants) {
                ant.buildTour();
                // 2. 对每只蚂蚁的路径应用2-opt局部搜索 [[83]]
                twoOpt(ant);
            }

            // 3. 更新全局最优解
            updateBestTour(ants);

            // 4. 更新信息素 (MMAS策略: 全局最优蚂蚁更新) [[86]]
            updatePheromones();

            if (iter % 10 == 0) {
                System.out.printf("Iteration %d: Best tour length = %.2f%n", iter, bestTourLength);
            }
        }

        System.out.println("---------------------------------------------------------");
        System.out.println("Optimization finished.");
        System.out.printf("Best tour length found: %.2f%n", bestTourLength);
        System.out.println("Best tour: " + bestTour.stream().map(Object::toString).collect(Collectors.joining(" -> ")) + " -> " + bestTour.get(0));
    }

    /**
     * 选择下一个城市
     */
    public int selectNextCity(Ant ant, int currentCity) {
        List<Integer> candidates = new ArrayList<>();
        // 从候选列表中选择 [[330]]
        for (int cityId : candidateLists[currentCity]) {
            if (!ant.visited[cityId]) {
                candidates.add(cityId);
            }
        }

        // 如果候选列表中的城市都已访问过，则从所有未访问城市中选择
        if (candidates.isEmpty()) {
            for (int i = 0; i < numCities; i++) {
                if (!ant.visited[i]) {
                    candidates.add(i);
                }
            }
        }

        double[] probabilities = new double[candidates.size()];
        double probSum = 0.0;

        for (int i = 0; i < candidates.size(); i++) {
            int toCity = candidates.get(i);
            double pheromone = Math.pow(pheromoneMatrix[currentCity][toCity], alpha);
            double heuristic = Math.pow(1.0 / distanceMatrix[currentCity][toCity], beta);
            probabilities[i] = pheromone * heuristic;
            probSum += probabilities[i];
        }

        // 轮盘赌选择
        double r = random.nextDouble() * probSum;
        double cumulativeProb = 0.0;
        for (int i = 0; i < candidates.size(); i++) {
            cumulativeProb += probabilities[i];
            if (cumulativeProb >= r) {
                return candidates.get(i);
            }
        }

        return candidates.get(candidates.size() - 1); // fallback
    }

    /**
     * 2-opt 局部搜索优化路径 [[87]]
     */
    private void twoOpt(Ant ant) {
        boolean improved = true;
        while (improved) {
            improved = false;
            for (int i = 0; i < numCities - 1; i++) {
                for (int j = i + 1; j < numCities; j++) {
                    int i_plus_1 = (i + 1) % numCities;
                    int j_plus_1 = (j + 1) % numCities;

                    int c1 = ant.tour.get(i);
                    int c2 = ant.tour.get(i_plus_1);
                    int c3 = ant.tour.get(j);
                    int c4 = ant.tour.get(j_plus_1);

                    double currentEdgeLength = distanceMatrix[c1][c2] + distanceMatrix[c3][c4];
                    double newEdgeLength = distanceMatrix[c1][c3] + distanceMatrix[c2][c4];

                    if (newEdgeLength < currentEdgeLength) {
                        // 翻转路径段 (i+1, ..., j)
                        List<Integer> sublist = ant.tour.subList(i + 1, j + 1);
                        Collections.reverse(sublist);

                        // 更新路径长度
                        ant.tourLength = ant.tourLength - currentEdgeLength + newEdgeLength;
                        improved = true;
                    }
                }
            }
        }
    }

    /**
     * 更新全局最优解
     */
    private void updateBestTour(Ant[] ants) {
        for (Ant ant : ants) {
            if (ant.tourLength < bestTourLength) {
                bestTourLength = ant.tourLength;
                bestTour = new ArrayList<>(ant.tour);
            }
        }
    }

    /**
     * 更新信息素矩阵
     */
    private void updatePheromones() {
        // 1. 信息素蒸发 [[35]]
        for (int i = 0; i < numCities; i++) {
            for (int j = 0; j < numCities; j++) {
                pheromoneMatrix[i][j] *= (1.0 - rho);
            }
        }

        // 2. 全局最优蚂蚁增加信息素 [[86]]
        if (bestTour != null) {
            double pheromoneToAdd = q / bestTourLength;
            for (int i = 0; i < numCities - 1; i++) {
                int from = bestTour.get(i);
                int to = bestTour.get(i + 1);
                pheromoneMatrix[from][to] += pheromoneToAdd;
                pheromoneMatrix[to][from] += pheromoneToAdd; // 对称TSP
            }
            // 连接终点和起点
            int last = bestTour.get(numCities - 1);
            int first = bestTour.get(0);
            pheromoneMatrix[last][first] += pheromoneToAdd;
            pheromoneMatrix[first][last] += pheromoneToAdd;
        }

        // 3. MMAS: 限制信息素在[τ_min, τ_max]之间 (本实现简化，可以作为扩展点)
        // double tauMax = 1.0 / (rho * bestTourLength);
        // double tauMin = tauMax / (2.0 * numCities);
        // for(int i=0; i<numCities; i++){
        //     for(int j=0; j<numCities; j++){
        //         pheromoneMatrix[i][j] = Math.max(tauMin, Math.min(tauMax, pheromoneMatrix[i][j]));
        //     }
        // }
    }

    // 蚂蚁使用的贪心算法，用于估算初始路径长度
}
