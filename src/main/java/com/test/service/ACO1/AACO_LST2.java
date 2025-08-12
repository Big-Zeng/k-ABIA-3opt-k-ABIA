package com.test.service.ACO1;

/**
 * @Author zxf
 * @Date 2025/8/2 10:33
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

/**
 * AACO-LST算法实现（严格遵循Algorithm 1结构）
 * @Author zxf
 * @Date 2025/7/29 10:26
 */
public class AACO_LST2 {
    // 算法参数（来自伪代码和公式定义）
    private int ncmax;          // 最大迭代次数
    private double epsilon;     // ε
    private double lambda;      // λ
    private double Q;           // 信息素常量
    private double rho0;        // 初始信息素挥发率
    private double omega;       // 自适应权重

    // 结果输出
    private List<Integer> Rbest;  // 最优路径
    private double Lbest;         // 最优解

    // 算法数据结构
    private double[][] dist;     // 城市间距离矩阵
    private double[][] tau;      // 信息素矩阵
    private double[][] eta;       // 启发式信息矩阵
    private int n;               // 城市数量
    private int m;               // 蚂蚁数量
    private Random rand = new Random();
    private int stagnationCount = 0; // 最优解连续未改进次数

    public AACO_LST2(double[][] coords, int[][] dis, int ncmax, double epsilon, double lambda,
                    double Q, double rho0, double omega) {
        // 初始化参数
        this.ncmax = ncmax;
        this.epsilon = epsilon;
        this.lambda = lambda;
        this.Q = Q;
        this.rho0 = rho0;
        this.omega = omega;
        this.n = coords.length;
        this.m = (int) Math.ceil(1.5 * n);  // 蚂蚁数量为城市数的1.5倍

        // 初始化数据矩阵
        initDistanceMatrix(coords, dis);
        initPheromoneMatrix();
        initHeuristicMatrix();
    }
    // 初始化距离矩阵（步骤1）
    private void initDistanceMatrix(double[][] coords, int[][] distMatrix) {
        dist = new double[n][n];
        if (distMatrix != null) {
            // 使用提供的距离矩阵
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    dist[i][j] = distMatrix[i][j];
                }
            }
        } else {
            // 计算欧几里得距离
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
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
    }


    // 初始化信息素矩阵（算法步骤1）
    private void initPheromoneMatrix() {
        tau = new double[n][n];
        double initValue = 1.0; // 初始信息素浓度
        for (int i = 0; i < n; i++) {
            Arrays.fill(tau[i], initValue);
        }
    }

    // 初始化启发式信息矩阵（公式相关）
    private void initHeuristicMatrix() {
        eta = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i == j) {
                    eta[i][j] = 0;
                } else {
                    eta[i][j] = 1.0 / (dist[i][j] + 1e-10); // 避免除零错误
                }
            }
        }
    }

    // 蚂蚁类
    private class Ant {
        List<Integer> tour = new ArrayList<>();   // 当前路径
        boolean[] visited;                        // 已访问城市
        double tourLength;                        // 路径长度
        Set<Integer> allowed;                      // 允许访问的城市（伪代码中的allowed_k）

        public Ant() {
            visited = new boolean[n];
            allowed = new HashSet<>();
            for (int i = 0; i < n; i++) {
                allowed.add(i);
            }
        }

        // 构建路径（算法步骤5-11）
        public void buildTour(int nc) {
            // 随机起始城市
            int start = rand.nextInt(n);
            tour.add(start);
            visited[start] = true;
            allowed.remove(start);

            // 逐个选择城市
            for (int i = 1; i < n; i++) {
                // 选择下一个城市（算法步骤7）
                int next = selectNextCity(tour.get(i-1), nc);
                tour.add(next);
                visited[next] = true;
                allowed.remove(next);

                // 局部信息素更新（算法步骤9，公式13）
                updateLocalPheromone(tour.get(i-1), next);
            }

            // 回到起点形成闭环
            tour.add(tour.get(0));
            tourLength = calculateTourLength();
        }

        // 状态转移概率（公式10）
        private int selectNextCity(int current, int nc) {
            // 步骤1：计算自适应参数（公式8-9）
            double alpha = adaptiveAlpha(nc);
            double beta = adaptiveBeta(nc);

            // 步骤2：计算所有允许城市的分母值（公式10分母）
            double denominator = 0.0;
            List<Integer> allowedList = new ArrayList<>();

            for (int j = 0; j < n; j++) {
                if (allowed.contains(j)) {
                    // 分子部分：[τ_{ij}(t)]^{α(t)} · [η_{ij}(t)]^{β(t)}
                    double numerator = Math.pow(tau[current][j], alpha) *
                            Math.pow(eta[current][j], beta);
                    denominator += numerator;
                    allowedList.add(j);
                }
            }

            // 分母为0时的保护机制
            if (Math.abs(denominator) < 1e-10) {
                // 分母接近0，随机选择一个允许的城市
                return allowedList.get(rand.nextInt(allowedList.size()));
            }

            // 步骤3：显式计算每个城市的概率（公式10）
            double r = rand.nextDouble(); // 生成[0,1)的随机数
            double cumulative = 0.0;

            for (int j : allowedList) {
                // 分子部分：[τ_{ij}(t)]^{α(t)} · [η_{ij}(t)]^{β(t)}
                double numerator = Math.pow(tau[current][j], alpha) *
                        Math.pow(eta[current][j], beta);

                // 除法操作：分子/分母
                double probability = numerator / denominator; // 显式除法体现公式

                cumulative += probability;
                if (cumulative >= r) {
                    return j; // 返回选中的城市
                }
            }

            // 备用机制（理论上不应执行到此处）
            return allowedList.get(rand.nextInt(allowedList.size()));
        }

        // 自适应参数α（公式8）
        private double adaptiveAlpha(int nc) {
            double r1 = rand.nextDouble();
            return Math.cos((r1 * nc * Math.PI) / (2 * ncmax)) + 2; // A=2
        }

        // 自适应参数β（公式9）
        private double adaptiveBeta(int nc) {
            double r2 = rand.nextDouble();
            return Math.sin((r2 * nc * Math.PI) / (2 * ncmax)) + 3; // B=3
        }

        // 计算路径长度
        private double calculateTourLength() {
            double length = 0;
            for (int i = 0; i < tour.size() - 1; i++) {
                int from = tour.get(i);
                int to = tour.get(i + 1);
                length += dist[from][to];
            }
            return length;
        }
    }

    // 局部信息素更新（公式13）
    private void updateLocalPheromone(int i, int j) {
        double Lnn = calculateNNHeuristic();
        double delta = epsilon / (m * Lnn);
        tau[i][j] = (1 - epsilon) * tau[i][j] + delta;
        tau[j][i] = tau[i][j]; // 对称更新
    }

    // 计算最近邻启发式路径长度（公式13中的Lnn）
    private double calculateNNHeuristic() {
        double length = 0;
        boolean[] visited = new boolean[n];
        int current = rand.nextInt(n);
        int start = current;
        visited[current] = true;

        for (int i = 1; i < n; i++) {
            int next = -1;
            double minDist = Double.MAX_VALUE;
            for (int j = 0; j < n; j++) {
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

    // 简化局部优化（公式11-12）
    private List<Integer> simplifiedOptimization(List<Integer> route) {
        List<Integer> newRoute = new ArrayList<>(route);
        int size = newRoute.size();

        for (int i = 0; i < size - 3; i++) {
            int p0 = newRoute.get(i);
            int p1 = newRoute.get(i + 1);
            int p2 = newRoute.get(i + 2);
            int p3 = newRoute.get(i + 3);

            // 公式12：计算两种路径长度
            double L1 = dist[p0][p1] + dist[p2][p3];
            double L2 = dist[p0][p2] + dist[p1][p3];

            // 公式11：替换判断
            if (L2 < L1) {
                // 交换节点
                Collections.swap(newRoute, i + 1, i + 2);
                return newRoute; // 优化后返回新路径
            }
        }
        return newRoute;
    }

    // 全局信息素更新（公式14-16）
    private void updateGlobalPheromone(List<Ant> ants, int nc) {
        // 自适应调整ρ（公式16）
        double rho = adaptiveRho(nc);

        // 信息素挥发（公式14第一部分）
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                tau[i][j] *= (1 - rho);
            }
        }

        // 精英蚂蚁排序（前λ·m只）
        Collections.sort(ants, Comparator.comparingDouble(a -> a.tourLength));
        int eliteCount = (int)(lambda * m);

        // 精英蚂蚁信息素增强（公式14第二部分和15）
        for (int k = 0; k < eliteCount; k++) {
            Ant ant = ants.get(k);
            double deposit = (eliteCount - k) * Q / ant.tourLength;

            // 更新路径上的信息素
            for (int i = 0; i < ant.tour.size() - 1; i++) {
                int from = ant.tour.get(i);
                int to = ant.tour.get(i + 1);
                tau[from][to] += deposit;
                tau[to][from] = tau[from][to]; // 对称更新
            }
        }
    }

    // 自适应ρ调整（公式16）
    private double adaptiveRho(int nc) {
        if (nc > omega * ncmax && stagnationCount > 30) { // s0=30
            return rho0 * 0.8; // γ=0.8
        }
        return rho0;
    }

    // 运行主算法（Algorithm 1）
    public void run() {
        Rbest = null;
        Lbest = Double.MAX_VALUE;

        // 算法主循环（步骤4）
        for (int nc = 0; nc < ncmax; nc++) {
            List<Ant> ants = new ArrayList<>();
            boolean improved = false;

            // 蚂蚁构建路径（步骤5-11）
            for (int k = 0; k < m; k++) {
                Ant ant = new Ant();
                ant.buildTour(nc);
                ants.add(ant);

                // 检查是否找到更优解
                if (ant.tourLength < Lbest) {
                    Lbest = ant.tourLength;
                    Rbest = new ArrayList<>(ant.tour);
                    improved = true;
                }
            }

            // 更新停滞计数器
            if (improved) {
                stagnationCount = 0;
            } else {
                stagnationCount++;
            }

            // 计算路径长度（步骤12）
            double bestInIter = Collections.min(ants, Comparator.comparingDouble(a -> a.tourLength)).tourLength;

            // 精英局部优化（步骤13，公式11-12）
            Collections.sort(ants, Comparator.comparingDouble(a -> a.tourLength));
            int eliteCount = (int)(lambda * m);
            for (int k = 0; k < eliteCount; k++) {
                Ant ant = ants.get(k);
                // 使用完整路径（不含最后的闭环节点）进行优化
                List<Integer> optimizedRoute = simplifiedOptimization(
                        ant.tour.subList(0, ant.tour.size() - 1)
                );
                optimizedRoute.add(optimizedRoute.get(0)); // 闭合路径
                double optimizedLength = calculateTourLength(optimizedRoute);

                if (optimizedLength < ant.tourLength) {
                    ant.tour = optimizedRoute;
                    ant.tourLength = optimizedLength;
                }
            }

            // 全局信息素更新（步骤14-15）
            updateGlobalPheromone(ants, nc);

            // 记录迭代信息
            if (nc % 10 == 0) {
                System.out.printf("Iter %4d: Best=%.2f, IterBest=%.2f, ρ=%.4f%n",
                        nc, Lbest, bestInIter, adaptiveRho(nc));
            }
        }

        // 输出最终结果（步骤19-20）
        System.out.printf("%nOptimal tour length: %.2f%n", Lbest);
        System.out.println("Optimal route: " + Rbest);
    }

    // 辅助方法：计算路径长度
    private double calculateTourLength(List<Integer> tour) {
        double length = 0;
        for (int i = 0; i < tour.size() - 1; i++) {
            int from = tour.get(i);
            int to = tour.get(i + 1);
            length += dist[from][to];
        }
        return length;
    }
    public static void main(String[] args) {
        // 输入参数（论文示例值）
        int ncmax = 200;    // 最大迭代次数
        double epsilon = 0.1;   // ε
        double lambda = 0.1; // 精英比例
        double Q = 100.0;    // 信息素常量
        double rho0 = 0.3;   // 初始信息素挥发率
        double omega = 0.7;  // 自适应权重
        double gamma = 0.8; // 自适应ρ调整系数


        String k = "eil101.tsp"; // 示例数据集名称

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



        // 创建算法实例并运行
        AACO_LST2 solver = new AACO_LST2(nodeCoords, dis, ncmax, epsilon, lambda, Q, rho0, omega);
        solver.run();
    }
}