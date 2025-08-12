package com.test.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author zxf
 * @Date 2025/2/20 10:59
 */
@Data
@NoArgsConstructor
public class Cluster {


    private UserAllocation center;

    private double radius;

    private int clusterId;

    public List<UserAllocation> clients = new ArrayList<>();



    public Cluster(UserAllocation center) {
        this.center = center;
    }

    // 计算簇的中心点
    public UserAllocation calculateCenter() {
        if (clients.isEmpty()) {
            return null; // 如果簇为空，返回null
        }

        double sumX = 0.0;
        double sumY = 0.0;

        // 计算所有点的 x 和 y 坐标和
        for (UserAllocation point : clients) {
            sumX += point.getUserLocation().x;
            sumY += point.getUserLocation().y;
        }

        // 计算均值，返回中心点
        double centerX = sumX / clients.size();
        double centerY = sumY / clients.size();

        return new UserAllocation(new Point(centerX, centerY));
    }

    public ClusterNearInfo findNearestUser(Cluster cluster, int[][] dis) {
        ClusterNearInfo clusterNearInfo = new ClusterNearInfo();
        double minDis = Double.MAX_VALUE;

        for (int i = 0; i < clients.size(); i++) {
            for (int j = 0; j < cluster.getClients().size(); j++) {
                if (dis[clients.get(i).getAreaInnerId()][cluster.getClients().get(j).getAreaInnerId()] < minDis) {
                    minDis = dis[clients.get(i).getAreaInnerId()][cluster.getClients().get(j).getAreaInnerId()];
                    clusterNearInfo.setNearUser(cluster.getClients().get(j));
                    clusterNearInfo.setNowUser(clients.get(i));
                    clusterNearInfo.setNowUserList(clients);
                    clusterNearInfo.setNearUserList(cluster.getClients());
                    clusterNearInfo.setMinDis(minDis);
                    clusterNearInfo.setNearClusterId(i);
                    clusterNearInfo.setOtherClusterId(j);
                }
            }
        }

        return clusterNearInfo;

    }
}
