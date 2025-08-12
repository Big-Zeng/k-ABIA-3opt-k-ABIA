package com.test.service;

/**
 * @Author zxf
 * @Date 2025/7/29 12:25
 */

import java.util.*;

// 基于改进LKH算法的TSP求解示例
import java.util.*;

// 基于改进LKH算法的TSP求解示例（使用3-opt）
public class ImprovedLKH {
    int n;                      // 城市数
    double[][] dist;            // 距离矩阵
    int[][] candidates;         // 每个城市的候选邻居列表
    int CANDIDATE_NUM = 50;     // 每个城市候选集大小（可调参）
    boolean relaxGain = true;   // 是否放松正增益准则（Ammann 2024）

    public ImprovedLKH(double[][] distMatrix) {
        this.dist = distMatrix;
        this.n = distMatrix.length;
        this.candidates = new int[n][CANDIDATE_NUM];
    }

    void initCandidateSets(int numRandomTours) {
        for (int i = 0; i < n; i++) {
            Integer[] idx = new Integer[n];
            for (int k = 0; k < n; k++) idx[k] = k;
            final int iFinal = i;
            Arrays.sort(idx, Comparator.comparingDouble(k -> dist[iFinal][k]));
            for (int j = 0; j < CANDIDATE_NUM; j++) {
                candidates[i][j] = idx[j + 1];
            }
        }
        Random rand = new Random(0);
        for (int t = 0; t < numRandomTours; t++) {
            List<Integer> tour = randomTour(rand);
            for (int i = 0; i < n; i++) {
                int u = tour.get(i);
                int v = tour.get((i + 1) % n);
                int replaceIdx = CANDIDATE_NUM - 1;
                candidates[u][replaceIdx] = v;
            }
        }
    }

    List<Integer> randomTour(Random rand) {
        List<Integer> tour = new ArrayList<>();
        for (int i = 0; i < n; i++) tour.add(i);
        Collections.shuffle(tour, rand);
        return tour;
    }

    int[] nearestNeighborSolution() {
        boolean[] used = new boolean[n];
        int[] tour = new int[n];
        int curr = 0;
        tour[0] = curr;
        used[curr] = true;
        for (int i = 1; i < n; i++) {
            int best = -1;
            double bestDist = Double.MAX_VALUE;
            for (int j = 0; j < n; j++) {
                if (!used[j] && dist[curr][j] < bestDist) {
                    bestDist = dist[curr][j];
                    best = j;
                }
            }
            tour[i] = best;
            used[best] = true;
            curr = best;
        }
        return tour;
    }

    double tourLength(int[] tour) {
        double sum = 0;
        for (int i = 0; i < n; i++) {
            int u = tour[i];
            int v = tour[(i + 1) % n];
            sum += dist[u][v];
        }
        return sum;
    }

    int[] threeOptSearch(int[] tour) {
        boolean improved = true;
        while (improved) {
            improved = false;
            for (int i = 0; i < n - 5; i++) {
                for (int j = i + 2; j < n - 3; j++) {
                    for (int k = j + 2; k < n - 1; k++) {
                        double oldDist = dist[tour[i]][tour[i + 1]] + dist[tour[j]][tour[j + 1]] + dist[tour[k]][tour[(k + 1) % n]];

                        int[][] cases = {
                                {0, 1, 2}, {0, 2, 1}, {1, 0, 2}, {1, 2, 0},
                                {2, 0, 1}, {2, 1, 0}
                        };
                        for (int[] c : cases) {
                            int[] newTour = threeOptMove(tour, i, j, k, c);
                            if (newTour == null) continue;
                            double newLen = tourLength(newTour);
                            double delta = newLen - tourLength(tour);
                            if (delta < -1e-6 || (relaxGain && delta < 0.01)) {
                                tour = newTour;
                                improved = true;
                                break;
                            }
                        }
                        if (improved) break;
                    }
                    if (improved) break;
                }
                if (improved) break;
            }
        }
        return tour;
    }

    int[] threeOptMove(int[] tour, int i, int j, int k, int[] order) {
        if (i + 1 >= j || j + 1 >= k) return null;
        int[] s1 = Arrays.copyOfRange(tour, i + 1, j + 1);
        int[] s2 = Arrays.copyOfRange(tour, j + 1, k + 1);
        int[] s3 = new int[n - (k - i)];
        int idx = 0;
        for (int x = 0; x <= i; x++) s3[idx++] = tour[x];
        for (int x = k + 1; x < n; x++) s3[idx++] = tour[x];

        List<Integer> newList = new ArrayList<>();
        int[][] segments = {s1, s2, Arrays.copyOfRange(s3, 0, idx)};
        for (int segIdx : order) {
            for (int v : segments[segIdx]) newList.add(v);
        }
        int[] newTour = new int[n];
        for (int t = 0; t < newList.size(); t++) newTour[t] = newList.get(t);
        for (int t = newList.size(); t < n; t++) newTour[t] = -1;
        return newTour;
    }

    public int[] solve() {
        initCandidateSets(10);
        int[] bestTour = nearestNeighborSolution();
        bestTour = threeOptSearch(bestTour);
        double bestLen = tourLength(bestTour);
        System.out.println("Best length: " + bestLen);
        return bestTour;
    }

    public static void start(int[][] dis) {
        double[][] distanceMatrix = new double[dis.length][dis.length];
        for (int i = 0; i < dis.length; i++) {
            for (int j = 0; j < dis[i].length; j++) {
                distanceMatrix[i][j] = dis[i][j];
            }
        }

        ImprovedLKH solver = new ImprovedLKH(distanceMatrix);
        int[] tour = solver.solve();
        System.out.println("Tour: " + Arrays.toString(tour));
    }

    public static void main(String[] args) {
        int n = 100;
        double[][] dist = new double[n][n];
        Random rand = new Random(123);
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                double d = rand.nextDouble() * 100;
                dist[i][j] = dist[j][i] = d;
            }
            dist[i][i] = 0;
        }
        ImprovedLKH solver = new ImprovedLKH(dist);
        int[] tour = solver.solve();
        System.out.println("Tour: " + Arrays.toString(Arrays.copyOf(tour, 10)) + " ...");
    }
}
