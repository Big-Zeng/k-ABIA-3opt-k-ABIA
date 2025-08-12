package com.test.service.ACO1;

/**
 * @Author zxf
 * @Date 2025/7/29 10:26
 */

import java.util.*;

public class AdaptiveACO2 {
     double[][] coords = {{0,0},{1,5},{5,2},{6,6},{8,3},{2,7}}; // 示例坐标，可替换
     int N = coords.length;

     double alpha = 1.0, beta = 5.0;
     double epsilon = 0.1;
     double lambda = 0.1; // 局部搜索比例
     double rho = 0.3; // 初始信息素挥发
     double omega = 0.7; // 蒸发率自适应更新权重
     int s0 = 30; // 自适应起点
     double gamma = 0.8;
     double Q = 100.0;
     static Integer maxNoImprove = 500;

     int nAnts = (int)Math.ceil(1.5 * N);
     int nIter = 100;

     double[][] dist = new double[N][N];
     double[][] tau = new double[N][N];
     Random rand = new Random();

     int selectNext(int curr, boolean[] visited, double[][] eta, double q0) {
        if (rand.nextDouble() < q0) {
            double bestVal = -1; int bestCity = -1;
            for (int j = 0; j < N; j++) {
                if (!visited[j]) {
                    double val = Math.pow(tau[curr][j], alpha) * Math.pow(eta[curr][j], beta);
                    if (val > bestVal) { bestVal = val; bestCity = j; }
                }
            }
            return bestCity;
        } else {
            double sum = 0;
            double[] probs = new double[N];
            for (int j = 0; j < N; j++) {
                if (!visited[j]) {
                    double val = Math.pow(tau[curr][j], alpha) * Math.pow(eta[curr][j], beta);
                    probs[j] = val; sum += val;
                }
            }
            double r = rand.nextDouble() * sum, acc = 0;
            for (int j = 0; j < N; j++) {
                if (!visited[j]) {
                    acc += probs[j];
                    if (acc >= r) return j;
                }
            }
        }
        for (int j = 0; j < N; j++) if (!visited[j]) return j;
        return 0;
    }

     List<Integer> twoOpt(List<Integer> route) {
        double bestDist = totalLength(route);
        boolean improved = true;
         while (improved && maxNoImprove-- > 0) {
             improved = false;
             for (int i = 1; i < route.size() - 2; i++) {
                 for (int j = i + 1; j < route.size() - 1; j++) {
                     List<Integer> newRoute = new ArrayList<>(route);
                     Collections.reverse(newRoute.subList(i, j + 1));
                     double newDist = totalLength(newRoute);
                     if (newDist < bestDist) {
                         route = newRoute;
                         bestDist = newDist;
                         improved = true;
                         break;
                     }
                 }
                 if (improved) break;
             }
         }
        return route;
    }


    List<Integer> twoOpt2(List<Integer> route) {
        List<Integer> newRoute = new ArrayList<>(route);
        int n = newRoute.size();
        boolean improved = true;
        int maxNoImprove = 500; // 最大未改进次数限制

        while (improved && maxNoImprove-- > 0) {
            improved = false;
            int i = 0;
            while (i < n - 3) {
                int p0 = newRoute.get(i);
                int p1 = newRoute.get(i + 1);
                int p2 = newRoute.get(i + 2);
                int p3 = newRoute.get(i + 3);

                // 公式(12)计算
                double L1 = dist[p0][p1] + dist[p2][p3];
                double L2 = dist[p0][p2] + dist[p1][p3];

                // 公式(11)条件判断
                if (L2 < L1) {
                    // 反转子路径 [i+1, i+2]
                    Collections.reverse(newRoute.subList(i + 1, i + 3));
                    improved = true;

                    // 重置遍历（允许级联优化）
                    i = 0;
                } else {
                    i++;
                }
            }

            // 处理循环边界（最后节点连接起始节点）
            if (!improved && n >= 4) {
                int p0 = newRoute.get(n - 2);
                int p1 = newRoute.get(n - 1);
                int p2 = newRoute.get(0);
                int p3 = newRoute.get(1);

                double L1 = dist[p0][p1] + dist[p2][p3];
                double L2 = dist[p0][p2] + dist[p1][p3];

                if (L2 < L1) {
                    // 创建循环反转缓冲区
                    List<Integer> buffer = new ArrayList<>();
                    buffer.add(newRoute.get(n - 1));
                    buffer.add(newRoute.get(0));
                    Collections.reverse(buffer);

                    // 更新首尾节点
                    newRoute.set(n - 1, buffer.get(0));
                    newRoute.set(0, buffer.get(1));
                    improved = true;
                }
            }
        }
        return newRoute;
    }

     double totalLength(List<Integer> tour) {
        double len = 0;
        for (int k = 0; k < tour.size() - 1; k++) {
            len += dist[tour.get(k)][tour.get(k + 1)];
        }
        return len;
    }

    public  double start(double[][] coords, int[][] dis) {
        this.coords = coords;
        N = coords.length;
        nAnts = Math.ceil(1.5 * N) > 10 ? (int)Math.ceil(1.5 * N) : 10; // 至少10只蚂蚁
        dist = new double[N][N];
        for (int i = 0; i < dis.length; i++) {
            for (int i1 = 0; i1 < dis[i].length; i1++) {
                dist[i][i1] = dis[i][i1];
            }
        }
        tau = new double[N][N];

        //initDistance();
        for (int i = 0; i < N; i++) Arrays.fill(tau[i], 1.0);

        double[][] eta = new double[N][N];
        for (int i = 0; i < N; i++) for (int j = 0; j < N; j++)
            eta[i][j] = (i == j) ? 0 : 1.0 / (dist[i][j] + 1e-6);

        List<Integer> bestGlobal = null;
        double bestGlobalLen = Double.MAX_VALUE;
        double q0 = 0.5;

        for (int iter = 0; iter < nIter; iter++) {
            if (iter >= s0) {
                rho = (1 - omega) * rho + omega * (1.0 / (iter + 1));
                q0 = Math.min(0.95, q0 + 0.01);
            }

            List<List<Integer>> allTours = new ArrayList<>();
            List<Double> allLens = new ArrayList<>();

            for (int ant = 0; ant < nAnts; ant++) {
                boolean[] visited = new boolean[N];
                List<Integer> tour = new ArrayList<>();
                int current = rand.nextInt(N);
                tour.add(current); visited[current] = true;
                while (tour.size() < N) {
                    int next = selectNext(current, visited, eta, q0);
                    tour.add(next); visited[next] = true; current = next;
                }
                tour.add(tour.get(0));
                allTours.add(tour);
                allLens.add(totalLength(tour));
            }

            // 精英局部搜索
            int elites = (int)(lambda * nAnts);
            List<Integer> eliteIdx = new ArrayList<>();
            for (int i = 0; i < elites; i++) {
                int minIdx = -1; double minVal = Double.MAX_VALUE;
                for (int j = 0; j < allLens.size(); j++) {
                    if (!eliteIdx.contains(j) && allLens.get(j) < minVal) {
                        minVal = allLens.get(j); minIdx = j;
                    }
                }
                eliteIdx.add(minIdx);
                List<Integer> route = new ArrayList<>(allTours.get(minIdx).subList(0, N));
               route = twoOpt2(route);
                route.add(route.get(0));
                double len = totalLength(route);
                allTours.set(minIdx, route);
                allLens.set(minIdx, len);
            }

            int bestIdx = 0;
            for (int i = 1; i < allLens.size(); i++)
                if (allLens.get(i) < allLens.get(bestIdx)) bestIdx = i;

            List<Integer> bestRoute = allTours.get(bestIdx);
            double bestLen = allLens.get(bestIdx);
            if (bestLen < bestGlobalLen) {
                bestGlobalLen = bestLen;
                bestGlobal = bestRoute;
            }

            for (int i = 0; i < N; i++) for (int j = 0; j < N; j++) {
                tau[i][j] *= (1 - rho);
                if (tau[i][j] < epsilon) tau[i][j] = epsilon;
            }

            double deposit = gamma * Q / bestLen;
            for (int k = 0; k < bestRoute.size() - 1; k++) {
                int i = bestRoute.get(k), j = bestRoute.get(k + 1);
                tau[i][j] += deposit;
                tau[j][i] += deposit;
            }
        }
        System.out.println("最佳路径长度: " + bestGlobalLen);
        System.out.print("最佳路径: ");
        for (int city : bestGlobal) System.out.print(city + " ");
        System.out.println();
        return bestGlobalLen;


    }
}
