package com.test.service.Opt;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * @Author zxf
 * @Date 2025/3/2 14:24
 */
public class TSP3Opt {

        private static int calcDistance(City a, City b) {
            double dx = a.x - b.x;
            double dy = a.y - b.y;
            return (int) Math.round(Math.sqrt(dx*dx + dy*dy));
        }

        private static int nearestNeighbor(City[] cities, int[][] distances, int currentId) {
            int minDist = Integer.MAX_VALUE;
            int neighborId = -1;
            for (int i = 0; i < cities.length; i++) {
                if (!cities[i].visited && i != currentId && distances[currentId][i] < minDist) {
                    minDist = distances[currentId][i];
                    neighborId = i;
                }
            }
            return neighborId;
        }

        private static int bestMove(int[][] distances, int[] path, int i, int j, int k, int n) {
            int a = path[i];
            int b = path[(i+1)%n];
            int c = path[j];
            int d = path[(j+1)%n];
            int e = path[k];
            int f = path[(k+1)%n];

            int[] gains = new int[8];
            gains[0] = 0;
            gains[1] = distances[a][e] + distances[b][f] - distances[a][b] - distances[e][f];
            gains[2] = distances[c][e] + distances[d][f] - distances[c][d] - distances[e][f];
            gains[3] = distances[a][c] + distances[b][d] - distances[a][b] - distances[c][d];

            int deleted = distances[a][b] + distances[c][d] + distances[e][f];
            gains[4] = distances[a][c] + distances[b][e] + distances[d][f] - deleted;
            gains[5] = distances[a][e] + distances[d][b] + distances[c][f] - deleted;
            gains[6] = distances[a][d] + distances[e][c] + distances[b][f] - deleted;
            gains[7] = distances[a][d] + distances[e][b] + distances[c][f] - deleted;

            int bestCase = 0;
            int maxGain = 0;
            for (int m = 1; m < 8; m++) {
                if (gains[m] < maxGain) {
                    maxGain = gains[m];
                    bestCase = m;
                }
            }
            return bestCase;
        }

        private static void reverseSegment(int[] path, int start, int end, int n) {
            int size = (end - start + n) % n + 1;
            for (int i = 0; i < size/2; i++) {
                int left = (start + i) % n;
                int right = (end - i + n) % n;
                int temp = path[left];
                path[left] = path[right];
                path[right] = temp;
            }
        }

        private static void applyMove(int[] path, int bestCase, int i, int j, int k, int n) {
            switch (bestCase) {
                case 1:
                    reverseSegment(path, (k+1)%n, i, n);
                    break;
                case 2:
                    reverseSegment(path, (j+1)%n, k, n);
                    break;
                case 3:
                    reverseSegment(path, (i+1)%n, j, n);
                    break;
                case 4:
                    reverseSegment(path, (j+1)%n, k, n);
                    reverseSegment(path, (i+1)%n, j, n);
                    break;
                case 5:
                    reverseSegment(path, (k+1)%n, i, n);
                    reverseSegment(path, (i+1)%n, j, n);
                    break;
                case 6:
                    reverseSegment(path, (k+1)%n, i, n);
                    reverseSegment(path, (j+1)%n, k, n);
                    break;
                case 7:
                    reverseSegment(path, (k+1)%n, i, n);
                    reverseSegment(path, (i+1)%n, j, n);
                    reverseSegment(path, (j+1)%n, k, n);
                    break;
            }
        }

        public static void main(String[] args) throws IOException {
            // 读取输入文件
            List<City> cityList = new ArrayList<>();
            try (Scanner sc = new Scanner(new File("D:\\科研\\Yonggo\\算法\\ABIA\\augular-bisector-experiment\\src\\main\\java\\com\\test\\service\\Opt\\test-input-1.txt"))) {
                while (sc.hasNextInt()) {
                    int id = sc.nextInt();
                    int x = sc.nextInt();
                    int y = sc.nextInt();
                    cityList.add(new City(id, x, y));
                }
            }

            int n = cityList.size();
            City[] cities = cityList.toArray(new City[0]);
            int[][] distances = new int[n][n];
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    distances[i][j] = calcDistance(cities[i], cities[j]);
                }
            }

            // 生成初始路径
            int[] path = new int[n];
            Random rand = new Random();
            int start = rand.nextInt(n);
            cities[start].visited = true;
            path[0] = start;

            int current = start;
            int totalDist = 0;
            for (int i = 1; i < n; i++) {
                int next = nearestNeighbor(cities, distances, current);
                path[i] = next;
                totalDist += distances[current][next];
                cities[next].visited = true;
                current = next;
            }
            totalDist += distances[path[n-1]][path[0]];
            System.out.println("Initial NN distance: " + totalDist);

            // 3-opt优化
            boolean improved;
            do {
                improved = false;
                for (int i = 0; i < n; i++) {
                    for (int j = (i + 1) % n; j != i; j = (j + 1) % n) {
                        for (int k = (j + 1) % n; k != i; k = (k + 1) % n) {
                            int bestCase = bestMove(distances, path, i, j, k, n);
                            if (bestCase != 0) {
                                int oldDist = totalDist;
                                totalDist += calculateDelta(distances, path, i, j, k, bestCase);
                                applyMove(path, bestCase, i, j, k, n);
                                System.out.println("Improved to: " + totalDist);
                                improved = true;
                                break;
                            }
                        }
                        if (improved) break;
                    }
                    if (improved) break;
                }
            } while (improved);

            // 输出结果
            try (PrintWriter pw = new PrintWriter("output.txt")) {
                pw.println(totalDist);
                for (int node : path) {
                    pw.println(node);
                }
            }
        }

    private static int calculateDelta(int[][] distances, int[] path,
                                      int i, int j, int k, int bestCase) {
        int a = path[i];
        int b = path[(i+1) % path.length];
        int c = path[j];
        int d = path[(j+1) % path.length];
        int e = path[k];
        int f = path[(k+1) % path.length];

        switch (bestCase) {
            case 1: // Reverse segment after k
                return (distances[a][e] + distances[b][f])
                        - (distances[a][b] + distances[e][f]);

            case 2: // Reverse segment between j and k
                return (distances[c][e] + distances[d][f])
                        - (distances[c][d] + distances[e][f]);

            case 3: // Reverse segment between i and j
                return (distances[a][c] + distances[b][d])
                        - (distances[a][b] + distances[c][d]);

            case 4: // Swap two segments
                return (distances[a][c] + distances[b][e] + distances[d][f])
                        - (distances[a][b] + distances[c][d] + distances[e][f]);

            case 5: // Swap with one segment reversed
                return (distances[a][e] + distances[d][b] + distances[c][f])
                        - (distances[a][b] + distances[c][d] + distances[e][f]);

            case 6: // Swap with another reversal
                return (distances[a][d] + distances[e][c] + distances[b][f])
                        - (distances[a][b] + distances[c][d] + distances[e][f]);

            case 7: // Triple reversal
                return (distances[a][d] + distances[e][b] + distances[c][f])
                        - (distances[a][b] + distances[c][d] + distances[e][f]);

            default:
                return 0;
        }
    }

}

class City {
    int id, x, y;
    boolean visited;

    public City(int id, int x, int y) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.visited = false;
    }
}
