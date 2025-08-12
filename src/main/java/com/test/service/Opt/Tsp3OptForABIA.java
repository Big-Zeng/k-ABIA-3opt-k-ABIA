package com.test.service.Opt;

import com.test.model.UserAllocation;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author zxf
 * @Date 2025/3/2 16:15
 */
public class Tsp3OptForABIA {

    public static void tsp3Opt(UserAllocation[] path, int[][] distances, int totalDist) {
        int n = path.length;
        boolean improved;
        int step = 1;
        do {
            improved = false;
            for (int i = 0; i < n; i += 2) {
                for (int j = (i + step) % n; j != i; j = (j + step) % n) {
                    for (int k = (j + step) % n; k != i; k = (k + step) % n) {
                        int bestCase = bestMove(distances, path, i, j, k, n);
                        if (bestCase != 0) {
                           totalDist += calculateDelta(distances, path, i, j, k, bestCase);
                          applyMove(path, bestCase, i, j, k, n);
                            //    System.out.println("Improved to: " + totalDist);
                            improved = true;
                            break;
                        }
                    }
                    if (improved) break;
                }
                if (improved) break;
            }
        } while (improved);

       // System.out.println("Final distance: " + totalDist);

    }
    private static int calculateDelta(int[][] distances, UserAllocation[] path,
                                      int i, int j, int k, int bestCase) {
        int a = path[i].getAreaInnerId();
        int b = path[(i + 1) % path.length].getAreaInnerId();
        int c = path[j].getAreaInnerId();
        int d = path[(j + 1) % path.length].getAreaInnerId();
        int e = path[k].getAreaInnerId();
        int f = path[(k + 1) % path.length].getAreaInnerId();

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
    private static int bestMove(int[][] distances, UserAllocation[] path, int i, int j, int k, int n) {
        int a = path[i].getAreaInnerId();
        int b = path[(i + 1) % n].getAreaInnerId();
        int c = path[j].getAreaInnerId();
        int d = path[(j + 1) % n].getAreaInnerId();
        int e = path[k].getAreaInnerId();
        int f = path[(k + 1) % n].getAreaInnerId();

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


    private static void applyMove(UserAllocation[] path, int bestCase, int i, int j, int k, int n) {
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


    private static void reverseSegment(UserAllocation[] path, int start, int end, int n) {
        int size = (end - start + n) % n + 1;
        for (int i = 0; i < size/2; i++) {
            int left = (start + i) % n;
            int right = (end - i + n) % n;
            UserAllocation temp = path[left];
            path[left] = path[right];
            path[right] = temp;
        }
    }

}
