package com.test.service.ACO1;

/**
 * @Author zxf
 * @Date 2025/8/1 11:35
 */
import com.test.common.MDSCoordinateCalculator;
import com.test.model.Point;
import com.test.model.UserAllocation;
import io.github.lmores.tsplib.TsplibArchive;
import io.github.lmores.tsplib.atsp.AtspInstance;
import io.github.lmores.tsplib.tsp.TspInstance;

import java.io.File;
import java.io.IOException;
import java.util.*;

import static com.test.service.ExperimentalVersion2.evalXy;

public class AdaptiveACO_LST {
    private double[][] coords;
    private double[][] dist;
    private double[][] tau;
    private double[][] eta;
    private int N;
    private int nAnts;
    private int nIterMax;
    private Random rand = new Random();

    // 算法参数（默认值来自论文）
    private double alphaBase = 1.0;
    private double betaBase = 2.0;
    private double epsilon = 0.1;
    private double lambda = 0.1;
    private double rho0 = 0.3;
    private double omega = 0.7;
    private int s0 = 30;
    private double gamma = 0.8;
    private double Q = 100.0;
    private int stagnationCount = 0;
    private double globalBestLength = Double.MAX_VALUE;
    private List<Integer> globalBestRoute;

    public AdaptiveACO_LST(double[][] coords,double[][] dist) {
        this.coords = coords;
        this.N = coords.length;
        this.nAnts = (int) Math.ceil(1.5 * N);
        this.nIterMax = 1000;
        this.dist = dist;
      //  initDistanceMatrix();
        initPheromone();
        initHeuristicInfo();
    }

    // 初始化距离矩阵
    private void initDistanceMatrix() {
        dist = new double[N][N];
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                if (i == j) {
                    dist[i][j] = 0;
                } else {
                    double dx = coords[i][0] - coords[j][0];
                    double dy = coords[i][1] - coords[j][1];
                    dist[i][j] = Math.sqrt(dx * dx + dy * dy);
                }
            }
        }
    }

    // 初始化信息素矩阵
    private void initPheromone() {
        tau = new double[N][N];
        double initValue = 1.0 / (N * calculateNNHeuristic());
        for (int i = 0; i < N; i++) {
            Arrays.fill(tau[i], initValue);
        }
    }

    // 初始化启发式信息
    private void initHeuristicInfo() {
        eta = new double[N][N];
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                eta[i][j] = (i == j || dist[i][j] == 0) ?
                        1e-6 : 1.0 / dist[i][j];
            }
        }
    }

    // 计算最近邻启发式路径长度
    private double calculateNNHeuristic() {
        double length = 0;
        boolean[] visited = new boolean[N];
        int current = rand.nextInt(N);
        int start = current;
        visited[current] = true;

        for (int i = 1; i < N; i++) {
            int next = -1;
            double minDist = Double.MAX_VALUE;
            for (int j = 0; j < N; j++) {
                if (!visited[j] && dist[current][j] < minDist) {
                    minDist = dist[current][j];
                    next = j;
                }
            }
            if (next != -1) {
                length += minDist;
                visited[next] = true;
                current = next;
            }
        }
        length += dist[current][start];
        return length;
    }

    // 自适应参数计算（公式8-9）
    private double adaptiveAlpha(int iter) {
        double r1 = rand.nextDouble();
        return Math.cos((r1 * iter * Math.PI) / (2 * nIterMax)) + 2;
    }

    private double adaptiveBeta(int iter) {
        double r2 = rand.nextDouble();
        return Math.sin((r2 * iter * Math.PI) / (2 * nIterMax)) + 3;
    }

    // 状态转移规则（公式10）
    private int selectNextCity(int current, boolean[] visited, int iter) {
        double alpha = adaptiveAlpha(iter);
        double beta = adaptiveBeta(iter);
        double q = rand.nextDouble();
        double q0 = 0.5; // 固定探索概率

        if (q < q0) {
            // 开发模式：选择最优解
            double maxVal = -1;
            int bestCity = -1;
            for (int j = 0; j < N; j++) {
                if (!visited[j]) {
                    double val = Math.pow(tau[current][j], alpha) *
                            Math.pow(eta[current][j], beta);
                    if (val > maxVal) {
                        maxVal = val;
                        bestCity = j;
                    }
                }
            }
            return bestCity;
        } else {
            // 探索模式：轮盘赌选择
            double sum = 0;
            double[] probs = new double[N];
            for (int j = 0; j < N; j++) {
                if (!visited[j]) {
                    double val = Math.pow(tau[current][j], alpha) *
                            Math.pow(eta[current][j], beta);
                    probs[j] = val;
                    sum += val;
                }
            }

            if (sum == 0) {
                // 随机选择未访问城市
                List<Integer> available = new ArrayList<>();
                for (int j = 0; j < N; j++) {
                    if (!visited[j]) available.add(j);
                }
                return available.get(rand.nextInt(available.size()));
            }

            double r = rand.nextDouble() * sum;
            double cumulative = 0;
            for (int j = 0; j < N; j++) {
                if (!visited[j]) {
                    cumulative += probs[j];
                    if (cumulative >= r) {
                        return j;
                    }
                }
            }
        }
        return -1; // 不应执行此处
    }

    // 局部信息素更新（公式13）
    private void updateLocalPheromone(int i, int j) {
        double Lnn = calculateNNHeuristic();
        double delta = epsilon / (nAnts * Lnn);
        tau[i][j] = (1 - epsilon) * tau[i][j] + delta;
        tau[j][i] = tau[i][j]; // 对称更新
    }

    // 全局信息素更新（公式14-16）
    private void updateGlobalPheromone(List<Ant> ants, int iter) {
        // 自适应调整rho（公式16）
        double rho = rho0;
        if (iter > omega * nIterMax && stagnationCount > s0) {
            rho = gamma * rho;
        }

        // 信息素挥发
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                tau[i][j] *= (1 - rho);
            }
        }

        // 精英蚂蚁信息素增强
        Collections.sort(ants, Comparator.comparingDouble(a -> a.tourLength));
        int eliteCount = (int) (lambda * nAnts);

        for (int k = 0; k < eliteCount; k++) {
            Ant ant = ants.get(k);
            double deposit = (eliteCount - k + 1) * Q / ant.tourLength;

            for (int i = 0; i < N; i++) {
                int from = ant.tour.get(i);
                int to = ant.tour.get(i + 1);
                tau[from][to] += deposit;
                tau[to][from] = tau[from][to]; // 对称更新
            }
        }
    }

    // 简化2-opt优化（公式11-12）
    private List<Integer> simplified2Opt(List<Integer> route) {
        List<Integer> newRoute = new ArrayList<>(route);
        boolean improved = true;

        while (improved) {
            improved = false;
            for (int i = 0; i < newRoute.size() - 3; i += 2) {
                int p0 = newRoute.get(i);
                int p1 = newRoute.get(i + 1);
                int p2 = newRoute.get(i + 2);
                int p3 = newRoute.get(i + 3);

                double originalSum = dist[p0][p1] + dist[p2][p3];
                double newSum = dist[p0][p2] + dist[p1][p3];

                if (newSum < originalSum) {
                    Collections.swap(newRoute, i + 1, i + 2);
                    improved = true;
                }
            }
        }
        return newRoute;
    }

    // 蚂蚁类
    private class Ant {
        List<Integer> tour = new ArrayList<>();
        double tourLength;

        void buildTour(int iter) {
            boolean[] visited = new boolean[N];
            int current = rand.nextInt(N);
            tour.add(current);
            visited[current] = true;

            for (int i = 1; i < N; i++) {
                int next = selectNextCity(current, visited, iter);
                updateLocalPheromone(current, next);
                tour.add(next);
                visited[next] = true;
                current = next;
            }
            tour.add(tour.get(0)); // 返回起点
            tourLength = calculateTourLength(tour);
        }
    }

    // 计算路径长度
    private double calculateTourLength(List<Integer> tour) {
        double length = 0;
        for (int i = 0; i < tour.size() - 1; i++) {
            int from = tour.get(i);
            int to = tour.get(i + 1);
            length += dist[from][to];
        }
        return length;
    }

    // 主算法流程（Algorithm 1）
    public void run() {
        globalBestRoute = new ArrayList<>();
        List<Ant> ants = new ArrayList<>();

        for (int iter = 0; iter < nIterMax; iter++) {
            ants.clear();
            double iterationBestLength = Double.MAX_VALUE;
            List<Integer> iterationBestRoute = new ArrayList<>();

            // 蚂蚁构建路径
            for (int k = 0; k < nAnts; k++) {
                Ant ant = new Ant();
                ant.buildTour(iter);
                ants.add(ant);

                if (ant.tourLength < iterationBestLength) {
                    iterationBestLength = ant.tourLength;
                    iterationBestRoute = new ArrayList<>(ant.tour);
                }
            }

            // 精英蚂蚁局部优化
           /* Collections.sort(ants, Comparator.comparingDouble(a -> a.tourLength));
            int eliteCount = (int) (lambda * nAnts);
            for (int k = 0; k < eliteCount; k++) {
                Ant ant = ants.get(k);
                List<Integer> optimized = simplified2Opt(
                        ant.tour.subList(0, ant.tour.size() - 1)
                );
                optimized.add(optimized.get(0));
                double newLength = calculateTourLength(optimized);

                if (newLength < ant.tourLength) {
                    ant.tour = optimized;
                    ant.tourLength = newLength;
                }
            }*/

            // 更新全局最优解
            if (iterationBestLength < globalBestLength) {
                globalBestLength = iterationBestLength;
                globalBestRoute = new ArrayList<>(iterationBestRoute);
                stagnationCount = 0;
            } else {
                stagnationCount++;
            }

            // 全局信息素更新
            updateGlobalPheromone(ants, iter);

            // 打印迭代信息
            if (iter % 100 == 0) {
                System.out.printf("Iter %d: Best=%.2f, Global=%.2f%n",
                        iter, iterationBestLength, globalBestLength);
            }
        }

        // 输出最终结果
        System.out.printf("%nOptimal tour length: %.2f%n", globalBestLength);
        System.out.println("Optimal route: " + globalBestRoute);
    }

    public static void main(String[] args) {
        // 测试数据（柏林52城市）
        String k = "eil101.tsp";
            int[][] dis = null;
            int dimension = 0;
            double[][] nodeCoords = null;
            String instanceName = null;
            try {
                if (k.contains("atsp")) {
                    AtspInstance atspInstance = TsplibArchive.loadAtspInstance(k);
                    dis = atspInstance.materializeEdgeWeightsMatrix();
                    dimension = atspInstance.dimension();
                    nodeCoords = atspInstance.nodeCoords();
                    instanceName = atspInstance.name();
                } else {
                    TspInstance instance = TsplibArchive.loadTspInstance(k);
                    dis = instance.materializeEdgeWeightsMatrix();
                    dimension = instance.dimension();
                    nodeCoords = instance.nodeCoords();
                    instanceName = instance.name();
                }
            } catch (IOException e) {
                System.out.println("文件读取错误");
            }
            int flag = 0;
            if (Objects.isNull(nodeCoords) || (nodeCoords[0][0] == 0D && nodeCoords[0][1] == 0D)) {
                flag = 1;
                //先读取文件中的坐标
                String path;
                if (k.contains("atsp")) {
                    path = "data/ATSP/" + instanceName;
                } else {
                    path = "data/TSP/" + instanceName;
                }
                File[] files = new File(path).listFiles();
                if (files == null) { //如果文件夹为空，则利用MDS计算坐标
                    nodeCoords = MDSCoordinateCalculator.computeCoordinatesWithSymmetryCheck(dis, 2);
                }else{
                    for (File file : files) {
                        if (file.getName().contains("_xy")) {
                            nodeCoords= evalXy(file, dimension);
                        }
                    }
                }
            }
            System.out.println("正在处理文件：" + instanceName + "，维度：" + dimension);

            double[][] diss = new double[dimension][dimension];
            for (int i = 0; i < dimension; i++) {
                for (int j = 0; j < dimension; j++) {
                    diss[i][j] = dis[i][j];
                }
            }

        AdaptiveACO_LST solver = new AdaptiveACO_LST(nodeCoords, diss);
        solver.run();
    }
}