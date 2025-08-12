package com.test.service.LKH;
import java.util.*;

import java.util.*;

class Tour {
    private List<Integer> path;
    private double cost;
    private double[][] distanceMatrix;

    public Tour(double[][] distanceMatrix, List<Integer> cities) {
        this.distanceMatrix = distanceMatrix;
        this.path = new ArrayList<>(cities);
        this.cost = calculateCost();
    }

    public void randomTour() {
        Collections.shuffle(path);
        cost = calculateCost();
    }

    public double calculateCost() {
        double total = 0;
        for (int i = 0; i < path.size(); i++) {
            int j = (i + 1) % path.size();
            total += distanceMatrix[path.get(i)][path.get(j)];
        }
        return cost = total;
    }

    public List<Integer> getPath() {
        return new ArrayList<>(path);
    }

    public double getCost() {
        return cost;
    }

    public int getLastCityIndex() {
        return path.get(path.size() - 1);
    }

    public boolean threeOptWithNegativeGain(List<Integer> candidates) {
        boolean improved = false;
        for (int a = 0; a < path.size() - 5; a++) {
            for (int b = a + 1; b < path.size() - 3; b++) {
                for (int c = b + 1; c < path.size() - 1; c++) {
                    for (int d = c + 1; d < path.size(); d++) {
                        if (tryAll3OptCombinations(a, b, c, d)) {
                            improved = true;
                            calculateCost();
                            break;
                        }
                    }
                    if (improved) break;
                }
                if (improved) break;
            }
            if (improved) break;
        }
        return improved;
    }

    private boolean tryAll3OptCombinations(int a, int b, int c, int d) {
        double originalCost = getSegmentCost(a, b) + getSegmentCost(b, c) + getSegmentCost(c, d);
        double[] gains = new double[6];
        gains[0] = try3Opt(a, b, c, d, 0); // A-B-C-D → A-C-B-D
        gains[1] = try3Opt(a, b, c, d, 1); // A-B-C-D → A-C-D-B
        gains[2] = try3Opt(a, b, c, d, 2); // A-B-C-D → B-C-A-D
        gains[3] = try3Opt(a, b, c, d, 3); // A-B-C-D → B-D-C-A
        gains[4] = try3Opt(a, b, c, d, 4); // A-B-C-D → C-A-B-D
        gains[5] = try3Opt(a, b, c, d, 5); // A-B-C-D → C-D-A-B

        double bestGain = Arrays.stream(gains).min().getAsDouble();

        if (bestGain < 0 ||
                (bestGain < TSPSolver.NEGATIVE_GAIN_THRESHOLD * cost &&
                        Math.random() < Math.exp(bestGain / cost))) {
            applyBest3Opt(a, b, c, gains);
            return true;
        }
        return false;
    }

    private double getSegmentCost(int a, int b) {
        double cost = 0;
        for (int i = a; i < b; i++) {
            cost += distanceMatrix[path.get(i)][path.get((i + 1) % path.size())];
        }
        return cost;
    }

    private double try3Opt(int a, int b, int c, int d, int type) {
        double oldCost = getSegmentCost(a, b) + getSegmentCost(b, c) + getSegmentCost(c, d);
        List<Integer> newPath = new ArrayList<>();

        switch (type) {
            case 0: // A-B-C-D → A-C-B-D
                newPath.addAll(path.subList(0, a + 1));
                newPath.addAll(reverseSubList(path.subList(b, c + 1)));
                newPath.addAll(path.subList(c + 1, d + 1));
                break;
            case 1: // A-B-C-D → A-C-D-B
                newPath.addAll(path.subList(0, a + 1));
                newPath.addAll(path.subList(b, c + 1));
                newPath.addAll(reverseSubList(path.subList(c + 1, d + 1)));
                break;
            case 2: // A-B-C-D → B-C-A-D
                newPath.addAll(path.subList(a, b + 1));
                newPath.addAll(path.subList(b, c + 1));
                newPath.addAll(path.subList(0, a + 1));
                newPath.addAll(path.subList(c + 1, d + 1));
                break;
            case 3: // A-B-C-D → B-D-C-A
                newPath.addAll(path.subList(a, b + 1));
                newPath.addAll(reverseSubList(path.subList(c + 1, d + 1)));
                newPath.addAll(reverseSubList(path.subList(b, c + 1)));
                newPath.addAll(path.subList(0, a + 1));
                break;
            case 4: // A-B-C-D → C-A-B-D
                newPath.addAll(path.subList(b, c + 1));
                newPath.addAll(reverseSubList(path.subList(0, a + 1)));
                newPath.addAll(path.subList(a, b + 1));
                newPath.addAll(path.subList(c + 1, d + 1));
                break;
            case 5: // A-B-C-D → C-D-A-B
                newPath.addAll(path.subList(b, c + 1));
                newPath.addAll(path.subList(c + 1, d + 1));
                newPath.addAll(reverseSubList(path.subList(0, a + 1)));
                newPath.addAll(path.subList(a, b + 1));
                break;
        }

        double newCost = 0;
        for (int i = 0; i < newPath.size(); i++) {
            int j = (i + 1) % newPath.size();
            newCost += distanceMatrix[newPath.get(i)][newPath.get(j)];
        }

        return newCost - oldCost;
    }

    private List<Integer> reverseSubList(List<Integer> list) {
        List<Integer> reversed = new ArrayList<>(list);
        Collections.reverse(reversed);
        return reversed;
    }

    private void applyBest3Opt(int a, int b, int c, double[] gains) {
        int bestType = 0;
        double minGain = Double.MAX_VALUE;
        for (int i = 0; i < 4; i++) { // 只遍历有效的4种类型
            if (gains[i] < minGain) {
                minGain = gains[i];
                bestType = i;
            }
        }

        // 无重叠分段
        List<Integer> A = path.subList(0, a);
        List<Integer> B = path.subList(a, b);
        List<Integer> C = path.subList(b, c);
        List<Integer> D = path.subList(c, path.size());

        List<Integer> newPath = new ArrayList<>();
        switch (bestType) {
            case 0: // A-C-B-D
                newPath.addAll(A);
                newPath.addAll(C);
                newPath.addAll(B);
                newPath.addAll(D);
                break;
            case 1: // A-C-D-B
                newPath.addAll(A);
                newPath.addAll(C);
                newPath.addAll(D);
                newPath.addAll(B);
                break;
            case 2: // C-A-B-D
                newPath.addAll(C);
                newPath.addAll(A);
                newPath.addAll(B);
                newPath.addAll(D);
                break;
            case 3: // C-D-A-B
                newPath.addAll(C);
                newPath.addAll(D);
                newPath.addAll(A);
                newPath.addAll(B);
                break;
        }

        // 显式连接首尾，确保路径为闭环
        newPath.add(newPath.get(0));
        path = newPath;
    }

}