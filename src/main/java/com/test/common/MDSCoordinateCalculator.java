package com.test.common;
import org.apache.commons.math3.linear.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @Author zxf
 * @Date 2025/3/6 12:03
 */
public class MDSCoordinateCalculator {


    private static double[][] IntToDoubleArray(int[][] dis) {
        double[][] disDouble = new double[dis.length][dis.length];
        for (int i = 0; i < dis.length; i++) {
            for (int j = 0; j < dis.length; j++) {
                if(i == j)
                    disDouble[i][j] = 0;
                else
                    disDouble[i][j] = dis[i][j];
            }
        }
        return disDouble;
    }

    // 新增方法：处理非对称矩阵的MDS坐标计算
    public static double[][] computeCoordinatesWithSymmetryCheck(int[][] distanceMatrix, int k) {
        double[][] distances = IntToDoubleArray(distanceMatrix);
        if (!isSymmetric(distances)) {
            distances = makeSymmetric(distances);
        }
        return computeCoordinates(distances, k);
    }


    // 计算MDS坐标  如果是非对称矩阵，需要先转换为对称矩阵


    // 检查矩阵是否对称
    private static boolean isSymmetric(double[][] matrix) {
        int n = matrix.length;
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                if (Math.abs(matrix[i][j] - matrix[j][i]) > 1e-10) {
                    return false;
                }
            }
        }
        return true;
    }

    // 将矩阵转换为对称矩阵（取平均值）
    private static double[][] makeSymmetric(double[][] matrix) {
        int n = matrix.length;
        double[][] symmetric = new double[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                symmetric[i][j] = (matrix[i][j] + matrix[j][i]) / 2.0;
            }
        }
        return symmetric;
    }


    public static double[][] computeCoordinates(double[][] distanceMatrix, int k) {
        int n = distanceMatrix.length;
        RealMatrix D = MatrixUtils.createRealMatrix(distanceMatrix);

        // 计算平方距离矩阵
        RealMatrix Dsquared = D.copy();
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                Dsquared.setEntry(i, j, Math.pow(D.getEntry(i, j), 2));
            }
        }

        // 构造中心化矩阵 H = I - (1/n) * ee^T
        RealMatrix H = createCenteringMatrix(n);

        // 计算双中心化后的内积矩阵 B = -0.5 * H * D² * H
        RealMatrix B = H.multiply(Dsquared).multiply(H).scalarMultiply(-0.5);

        // 特征分解
        EigenDecomposition eig = new EigenDecomposition(B);
        List<Pair<Double, RealVector>> eigenPairs = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            double eigenvalue = eig.getRealEigenvalue(i);
            if (eigenvalue < 1e-10) continue; // 忽略负值和极小值
            RealVector eigenvector = eig.getEigenvector(i);
            eigenPairs.add(new Pair<>(eigenvalue, eigenvector));
        }

        // 按特征值降序排序
        Collections.sort(eigenPairs, (a, b) -> Double.compare(b.getFirst(), a.getFirst()));

        // 选取前k个特征向量构造坐标
        int dimensions = Math.min(k, eigenPairs.size());
        RealMatrix coordinates = MatrixUtils.createRealMatrix(n, dimensions);

        for (int i = 0; i < dimensions; i++) {
            Pair<Double, RealVector> pair = eigenPairs.get(i);
            double lambda = pair.getFirst();
            RealVector v = pair.getSecond();
            double scale = Math.sqrt(lambda);

            for (int j = 0; j < n; j++) {
                coordinates.setEntry(j, i, v.getEntry(j) * scale);
            }
        }

        coordinates = coordinates.scalarMultiply(-1);

        return coordinates.getData();
    }

    private static RealMatrix createCenteringMatrix(int n) {
        RealMatrix I = MatrixUtils.createRealIdentityMatrix(n);
        RealMatrix E = MatrixUtils.createRealMatrix(n, n);
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                E.setEntry(i, j, 1.0 / n);
            }
        }
        return I.subtract(E);
    }

    // 辅助类用于存储特征值和向量对
    private static class Pair<T, U> {
        private final T first;
        private final U second;

        public Pair(T first, U second) {
            this.first = first;
            this.second = second;
        }

        public T getFirst() {
            return first;
        }

        public U getSecond() {
            return second;
        }
    }

}
