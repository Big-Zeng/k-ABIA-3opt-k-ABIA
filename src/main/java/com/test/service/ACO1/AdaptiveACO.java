package com.test.service.ACO1;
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

/**
 * @Author zxf
 * @Date 2025/7/29 9:43
 */
public class AdaptiveACO {
    // 算法参数（来自论文表1）
    private final double epsilon = 0.1;   // ε
    private final double lambda = 0.1;    // λ
    private final double Q = 100.0;       // 信息素常量
    private final double rho0 = 0.3;      // 初始ρ
    private final double omega = 0.7;     // ω
    private final int s0 = 30;            // 停滞阈值
    private final double gamma = 0.8;     // γ
    private final int ncmax;              // 最大迭代次数

    // 问题数据
    private final int n;                  // 城市数量
    private final int m;                  // 蚂蚁数量
    private final double[][] dist;        // 距离矩阵
    private double[][] tau;               // 信息素矩阵
    private final double[][] eta;         // 启发式信息矩阵

    // 状态变量
    private List<Integer> bestTour = new ArrayList<>();
    private double bestLength = Double.MAX_VALUE;
    private int stagnationCount = 0;
    private double currentRho = rho0;

    // 随机数生成器
    private final Random rand = new Random();

    public AdaptiveACO(double[][] coords, int ncmax,int[][] dis) {
        this.ncmax = ncmax;
        this.n = coords.length;
        this.m = (int) Math.ceil(1.5 * n);

        // 初始化距离矩阵和启发式信息
        dist = new double[n][n];
        eta = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i == j) {
                    dist[i][j] = 0;
                    eta[i][j] = 0;
                } else {
                    dist[i][j] = dis[i][j];
                    eta[i][j] = 1.0 / dist[i][j];
                }
            }
        }

        // 初始化信息素矩阵（Algorithm 1 步骤1）
        initializePheromones();
    }

    // 初始化信息素（公式未明确，采用标准实现）
    private void initializePheromones() {
        tau = new double[n][n];
        double initialValue = 1.0; // 初始信息素值
        for (int i = 0; i < n; i++) {
            Arrays.fill(tau[i], initialValue);
        }
    }

    // 自适应α参数（公式8）
    private double adaptiveAlpha(int nc) {
        double r1 = rand.nextDouble();
        return Math.cos((r1 * nc * Math.PI) / (2 * ncmax)) + 2;
    }

    // 自适应β参数（公式9）
    private double adaptiveBeta(int nc) {
        double r2 = rand.nextDouble();
        return Math.sin((r2 * nc * Math.PI) / (2 * ncmax)) + 3;
    }

    // 状态转移规则（公式10）
    private int selectNextCity(int current, Set<Integer> allowed, int nc) {
        double alpha = adaptiveAlpha(nc);
        double beta = adaptiveBeta(nc);

        // 计算概率分母
        double denominator = 0.0;
        double[] probabilities = new double[n];

        for (int j = 0; j < n; j++) {
            if (allowed.contains(j)) {
                double value = Math.pow(tau[current][j], alpha) * Math.pow(eta[current][j], beta);
                denominator += value;
                probabilities[j] = value;
            }
        }

        // 轮盘赌选择
        double r = rand.nextDouble() * denominator;
        double cumulative = 0.0;
        for (int j = 0; j < n; j++) {
            if (allowed.contains(j)) {
                cumulative += probabilities[j];
                if (cumulative >= r) {
                    return j;
                }
            }
        }

        // 备用选择
        return allowed.iterator().next();
    }

    // 局部信息素更新（公式13）
    private void updateLocalPheromone(int i, int j, double Lnn) {
        double delta = epsilon / (m * Lnn);
        tau[i][j] = (1 - epsilon) * tau[i][j] + delta;
        tau[j][i] = tau[i][j]; // 对称更新
    }

    // 计算最近邻路径长度（用于公式13）
    private double calculateNearestNeighborLength() {
        double total = 0;
        boolean[] visited = new boolean[n];
        int current = rand.nextInt(n);
        int start = current;
        visited[current] = true;

        for (int step = 1; step < n; step++) {
            int next = -1;
            double minDist = Double.MAX_VALUE;

            for (int j = 0; j < n; j++) {
                if (!visited[j] && dist[current][j] < minDist) {
                    minDist = dist[current][j];
                    next = j;
                }
            }

            if (next != -1) {
                total += minDist;
                visited[next] = true;
                current = next;
            }
        }

        total += dist[current][start]; // 返回起点
        return total;
    }

    // 简化2-opt优化（公式11-12）
    private List<Integer> simplified2Opt(List<Integer> tour) {
        List<Integer> newTour = new ArrayList<>(tour);
        int size = newTour.size();
        boolean improved;

        do {
            improved = false;
            for (int i = 0; i < size - 3; i++) {
                int p0 = newTour.get(i);
                int p1 = newTour.get(i+1);
                int p2 = newTour.get(i+2);
                int p3 = newTour.get(i+3);

                // 公式12计算
                double L1 = dist[p0][p1] + dist[p2][p3];
                double L2 = dist[p0][p2] + dist[p1][p3];

                // 公式11判断
                if (L2 < L1) {
                    Collections.swap(newTour, i+1, i+2);
                    improved = true;
                }
            }
        } while (improved);

        return newTour;
    }

    // 全局信息素更新（公式14-16）
    private void updateGlobalPheromone(List<Ant> ants, int nc) {
        // 更新ρ值（公式16）
        if (nc > omega * ncmax && stagnationCount > s0) {
            currentRho = gamma * currentRho;
        }

        // 信息素挥发（公式14第一部分）
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                tau[i][j] *= (1 - currentRho);
            }
        }

        // 精英蚂蚁信息素增强（公式14-15）
        Collections.sort(ants, Comparator.comparingDouble(a -> a.tourLength));
        int eliteCount = (int) (lambda * m);

        for (int k = 0; k < eliteCount; k++) {
            Ant ant = ants.get(k);
            double weight = (eliteCount - k); // 公式15权重
            double deposit = weight * Q / ant.tourLength; // 公式15

            // 更新路径上的信息素
            for (int i = 0; i < ant.tour.size() - 1; i++) {
                int from = ant.tour.get(i);
                int to = ant.tour.get(i+1);
                tau[from][to] += deposit;
                tau[to][from] = tau[from][to]; // 对称更新
            }
        }
    }

    // 蚂蚁类
    private class Ant {
        List<Integer> tour = new ArrayList<>();
        double tourLength;

        void buildTour(int nc) {
            Set<Integer> allowed = new HashSet<>();
            for (int i = 0; i < n; i++) allowed.add(i);

            // 随机起始城市
            int start = rand.nextInt(n);
            tour.add(start);
            allowed.remove(start);

            int current = start;
            double Lnn = calculateNearestNeighborLength();

            // 构建路径（Algorithm 1 步骤5-11）
            while (!allowed.isEmpty()) {
                int next = selectNextCity(current, allowed, nc);
                tour.add(next);
                allowed.remove(next);

                // 局部信息素更新（Algorithm 1 步骤9）
                updateLocalPheromone(current, next, Lnn);
                current = next;
            }

            // 返回起点
            tour.add(start);
            tourLength = calculateTourLength(tour);
        }

        double calculateTourLength(List<Integer> path) {
            double length = 0;
            for (int i = 0; i < path.size() - 1; i++) {
                length += dist[path.get(i)][path.get(i+1)];
            }
            return length;
        }
    }

    // 主算法（Algorithm 1）
    public double run() {
        // 计算初始Lnn（用于局部信息素更新）
        double Lnn = calculateNearestNeighborLength();

        // 主循环（Algorithm 1 步骤4）
        for (int nc = 0; nc < ncmax; nc++) {
            List<Ant> ants = new ArrayList<>();
            boolean improved = false;

            // 蚂蚁构建路径（Algorithm 1 步骤5-11）
            for (int k = 0; k < m; k++) {
                Ant ant = new Ant();
                ant.buildTour(nc);
                ants.add(ant);

                // 更新全局最优
                if (ant.tourLength < bestLength) {
                    bestLength = ant.tourLength;
                    bestTour = new ArrayList<>(ant.tour);
                    improved = true;
                }
            }

            // 更新停滞计数器（公式16）
            stagnationCount = improved ? 0 : stagnationCount + 1;

            // 精英蚂蚁局部优化（Algorithm 1 步骤13）
            Collections.sort(ants, Comparator.comparingDouble(a -> a.tourLength));
            int eliteCount = (int) (lambda * m);
            for (int k = 0; k < eliteCount; k++) {
                Ant ant = ants.get(k);

                // 简化2-opt优化（排除最后一个节点）
                List<Integer> optimized = simplified2Opt(
                        ant.tour.subList(0, ant.tour.size() - 1)
                );
                optimized.add(optimized.get(0)); // 重新闭合路径
                double newLength = ant.calculateTourLength(optimized);

                if (newLength < ant.tourLength) {
                    ant.tour = optimized;
                    ant.tourLength = newLength;
                }
            }

            // 全局信息素更新（Algorithm 1 步骤14-16）
            updateGlobalPheromone(ants, nc);

            // 每100代打印进度
            if (nc % 100 == 0) {
                System.out.printf("Iter %4d: Best = %.2f, ρ = %.4f%n",
                        nc, bestLength, currentRho);
            }
        }

        // 输出最终结果（Algorithm 1 步骤19-20）
        System.out.printf("%nOptimal tour length: %.2f%n", bestLength);
        System.out.println("Optimal tour: " + bestTour);
        return bestLength;
    }

    public static void main(String[] args) {
        String k = "bier127.tsp"; // 示例数据集名称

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

        //构造可以使用的数据
        int i = 0;
        List<UserAllocation> userAllocations = new ArrayList<>();
        for (double[] nodeCoord : nodeCoords) {
            Point point = new Point(nodeCoord[0], nodeCoord[1]);
            userAllocations.add(new UserAllocation(point, i));
            i++;
        }

        // 创建算法实例（参数来自论文）
        AdaptiveACO solver = new AdaptiveACO(nodeCoords, 200, dis); // 1000次迭代
        solver.run();
    }
}
