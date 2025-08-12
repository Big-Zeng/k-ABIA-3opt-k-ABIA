package com.test.service;

import com.test.model.Cluster;
import com.test.model.Point;
import com.test.model.UserAllocation;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * @Author zxf
 * @Date 2025/2/20 11:08
 */
@Data
public class KMeans {
    private int k; // 聚类数
    private List<UserAllocation> points; // 数据点
    private List<Cluster> clusters; // 聚类结果

    private int[][] distances;

    public KMeans(int k, List<UserAllocation> points) {
        this.k = k;
        this.points = points;
        this.clusters = new ArrayList<>();
    }

    public void run() {
        // 随机选择K个初始聚类中心
        Random rand = new Random();
        for (int i = 0; i < k; i++) {
            UserAllocation center = points.get(rand.nextInt(points.size()));
            clusters.add(new Cluster(center));
        }

        boolean converged;
        do {
            // 清空每个簇的数据
            for (Cluster cluster : clusters) {
                cluster.getClients().clear();
            }
            // 将每个点分配给最近的簇
            for (UserAllocation point : points) {
                Cluster nearestCluster = findNearestCluster(point);
                nearestCluster.getClients().add(point);
            }
            // 更新每个簇的中心点
            converged = true;
            for (Cluster cluster : clusters) {
                UserAllocation newCenter = cluster.calculateCenter();
                if (Objects.nonNull(newCenter) && !(newCenter.getUserLocation().y == cluster.getCenter().getUserLocation().y)) {
                    converged = false;
                    cluster.setCenter(newCenter);
                }
            }
        } while (!converged);
    }

    /**
     * 查找最近的簇
     * date 2025/02/20
     *
     * @return {@link Cluster }
     */
    private Cluster findNearestCluster(UserAllocation point) {
        Cluster nearestCluster = clusters.get(0);
        double minDistance = point.getUserLocation().distanceTo(nearestCluster.getCenter().getUserLocation());
        for (Cluster cluster : clusters) {
            double distance = point.getUserLocation().distanceTo(cluster.getCenter().getUserLocation());
            if (distance < minDistance) {
                nearestCluster = cluster;
                minDistance = distance;
            }
        }
        return nearestCluster;
    }

}