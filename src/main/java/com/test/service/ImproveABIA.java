package com.test.service;

import com.test.common.Constant;
import com.test.model.Cluster;
import com.test.model.ClusterNearInfo;
import com.test.model.Spindle;
import com.test.model.UserAllocation;
import com.test.service.Opt.Tsp3OptForABIA;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.test.service.otherACO.Graph.distances;

/**
 * 改进ABIA算法
 *
 * @Author zxf
 * @Date 2025/2/19 9:54
 */
public class ImproveABIA {

    private static Integer TSP_TYPE = 1; //1表示TSP 2表示ATSP

    public List<UserAllocation> center(List<UserAllocation> points, int[][] dis, Integer tspType,int clusterNum) {
        this.TSP_TYPE = tspType;

        //k-means算法划分几个簇
        KMeans kMeans = new KMeans(clusterNum, points);
        kMeans.run();
//        for (Cluster cluster : kMeans.getClusters()) {
//            //对每个簇进行ABIA算法
//            List<UserAllocation> us = handleOneCluster(cluster, dis);
//           // us = opt3OneCluster(us, dis);
//            cluster.setClients(us);
//        }
//        StringBuilder stringBuilder = new StringBuilder();
//        for (int i = 0; i < kMeans.getClusters().size(); i++) {
//            stringBuilder.append("簇").append(i + 1).append("的点数量：  ").append(kMeans.getClusters().get(i).clients.size());
//
//        }
//        System.out.println(stringBuilder.toString());


        kMeans.getClusters().parallelStream().forEach(cluster -> {
            //对每个簇进行ABIA算法
            List<UserAllocation> us = handleOneCluster(cluster, dis);
            // us = opt3OneCluster(us, dis);
            cluster.setClients(us);
//          int sum = ATspService.readAllDis(us, dis);
//            System.out.println(sum);
        });

        //合并簇
        mergeCluster(kMeans.getClusters(), dis);
        return kMeans.getClusters().get(0).getClients();
    }


    private List<UserAllocation> opt3OneCluster(List<UserAllocation> clients, int[][] dis) {
        //对一个簇进行3-opt优化
        UserAllocation[] changeUser = new UserAllocation[clients.size() - 1];
        for (int i = 0; i < clients.size() - 1; i++) {
            changeUser[i] = clients.get(i);
        }
        int sum = ATspService.readAllDis(clients, dis);

        Tsp3OptForABIA.tsp3Opt(changeUser, dis, sum);

        clients.clear();
        for (UserAllocation userAllocation : changeUser) {
            clients.add(userAllocation);
        }
        clients.add(changeUser[0]);
        return clients;
    }

    private void mergeCluster(List<Cluster> clusters, int[][] dis) {
        //合并簇，从一个簇中找到离其他簇最近的点，将其加入到其他簇中
        Cluster firestCluster = clusters.get(0);
        if (clusters.size() == 1) {
            return;
        }
        //查看与哪个簇最近则合并
        double minDis = Double.MAX_VALUE;
        ClusterNearInfo minCluster = new ClusterNearInfo();
        Cluster suitCluster = null;
        for (int i = 1; i < clusters.size(); i++) {
            Cluster cluster = clusters.get(i);
            ClusterNearInfo clusterNearInfo = firestCluster.findNearestUser(cluster, dis);
            if (clusterNearInfo.getMinDis() < minDis) {
                minDis = clusterNearInfo.getMinDis();
                minCluster = clusterNearInfo;
                suitCluster = cluster;
            }
        }
        //合并两个簇的点
        firestCluster.setClients(mergeCluster(minCluster, dis));
        clusters.remove(suitCluster);
        if (clusters.size() > 1) {
            mergeCluster(clusters, dis);
        }
    }


    private List<UserAllocation> mergeCluster(ClusterNearInfo minCluster, int[][] dis) {
        //合并簇，从一个簇中找到离其他簇最近的点，将其加入到其他簇中,将userAllocation加入到cluster最近的点
        //TSP1:0-1-2-3-4-9-3-2-1-0    TSP2:2-3-4-9-3-2   则有几种情况分别将中间的点连接断开后再相连接。
        Integer nearClusterId = minCluster.getNearClusterId();
        Integer otherClusterId = minCluster.getOtherClusterId();
        //断开连接
        List<int[]> compareList;

        if (Objects.isNull(minCluster.getNowUserList()) || minCluster.getNowUserList().size() == 0) {
            return new ArrayList<>(minCluster.getNearUserList());
        }
        if(Objects.isNull(minCluster.getNearUserList()) || minCluster.getNearUserList().size() == 0) {
            return new ArrayList<>(minCluster.getNowUserList());
        }

        if (TSP_TYPE == 1) {
            compareList = fetchAdjoinPoint(nearClusterId, otherClusterId, minCluster.getNowUserList().size(), minCluster.getNearUserList().size());
        } else {
            compareList = aTSPAdjoinPoint(nearClusterId, otherClusterId, minCluster.getNowUserList().size(), minCluster.getNearUserList().size());
        }

        double minDis = Double.MAX_VALUE;
        int[] minDisIndex = new int[4];
        for (int[] ints : compareList) {
            double dis1 = judgeMinDis(ints[0], ints[1], ints[2], ints[3], dis, minCluster);
            if (dis1 < minDis) {
                minDis = dis1;
                minDisIndex = ints;
            }
        }
        if (TSP_TYPE == 1) {
            return joinCluster(minDisIndex[0], minDisIndex[1], minDisIndex[2], minDisIndex[3], minCluster);
        } else {
            return atspJoin(minDisIndex[0], minDisIndex[1], minDisIndex[2], minDisIndex[3], minCluster);
        }
    }


    private List<int[]> fetchAdjoinPoint(Integer nearClusterId, Integer otherClusterId, Integer sizeA, Integer sizeB) {
        // 假设 sizeA 是 nearClusterId 的环形大小，sizeB 是 otherClusterId 的环形大小
        return new ArrayList<int[]>() {
            {
                add(new int[]{
                        nearClusterId,
                        (nearClusterId + 1) % sizeA,                // nearClusterId 的环形+1
                        otherClusterId,
                        (otherClusterId + 1) % sizeB                // otherClusterId 的环形+1
                });
                add(new int[]{
                        nearClusterId,
                        (nearClusterId + 1) % sizeA,
                        (otherClusterId + 1) % sizeB,
                        otherClusterId
                });
                add(new int[]{
                        nearClusterId,
                        (nearClusterId + 1) % sizeA,
                        otherClusterId,
                        (otherClusterId - 1 + sizeB) % sizeB        // otherClusterId 的环形-1
                });
                add(new int[]{
                        nearClusterId,
                        (nearClusterId + 1) % sizeA,
                        (otherClusterId - 1 + sizeB) % sizeB,
                        otherClusterId
                });

                add(new int[]{
                        nearClusterId,
                        (nearClusterId - 1 + sizeA) % sizeA,        // nearClusterId 的环形-1
                        otherClusterId,
                        (otherClusterId - 1 + sizeB) % sizeB
                });
                add(new int[]{
                        nearClusterId,
                        (nearClusterId - 1 + sizeA) % sizeA,
                        (otherClusterId - 1 + sizeB) % sizeB,
                        otherClusterId
                });

                add(new int[]{
                        nearClusterId,
                        (nearClusterId - 1 + sizeA) % sizeA,
                        otherClusterId,
                        (otherClusterId + 1) % sizeB
                });
                add(new int[]{
                        nearClusterId,
                        (nearClusterId - 1 + sizeA) % sizeA,
                        (otherClusterId + 1) % sizeB,
                        otherClusterId
                });
            }
        };
    }


    /**
     * atsp的连接方式
     * 注意环形的连接方式
     * date 2025/03/05
     *
     * @return {@link List }<{@link int[] }>
     */
    private List<int[]> aTSPAdjoinPoint(Integer nearClusterId, Integer otherClusterId, Integer sizeA, Integer sizeB) {
        return new ArrayList<int[]>() {
            {
                add(new int[]{ //a->j,i->c
                        nearClusterId,
                        (nearClusterId + 1) % sizeA,                // nearClusterId 的环形+1
                        otherClusterId,
                        (otherClusterId + 1) % sizeB                // otherClusterId 的环形+1
                });
                add(new int[]{ //a->i,k->c
                        nearClusterId,
                        (nearClusterId + 1) % sizeA,
                        (otherClusterId - 1 + sizeB) % sizeB,
                        otherClusterId
                });

                add(new int[]{ //b->i, k->a
                        (nearClusterId - 1 + sizeA) % sizeA,
                        nearClusterId,
                        (otherClusterId - 1 + sizeB) % sizeB,
                        otherClusterId
                });

                add(new int[]{ //b->j,i->a
                        (nearClusterId - 1 + sizeA) % sizeA,
                        nearClusterId,
                        otherClusterId,
                        (otherClusterId + 1) % sizeB
                });
            }
        };
    }

    /**
     * 分别判断两种连接方式的距离
     * 利用断开连接
     * date 2025/02/21
     *
     * @return double
     */
    private double judgeMinDis(int firstClusterIndex1, int firstClusterIndex2, int otherClusterIndex1, int otherClusterIndex2, int[][] dis, ClusterNearInfo minCluster) {

        List<UserAllocation> nowUserList = minCluster.getNowUserList();
        List<UserAllocation> nearUserList = minCluster.getNearUserList();

        double removeDis = dis[nowUserList.get(firstClusterIndex1).getAreaInnerId()][nowUserList.get(firstClusterIndex2).getAreaInnerId()] +
                dis[nearUserList.get(otherClusterIndex1).getAreaInnerId()][nearUserList.get(otherClusterIndex2).getAreaInnerId()];

        double addDis1;
        if (TSP_TYPE == 1) {
            addDis1 = dis[nowUserList.get(firstClusterIndex1).getAreaInnerId()][nearUserList.get(otherClusterIndex1).getAreaInnerId()] +
                    dis[nowUserList.get(firstClusterIndex2).getAreaInnerId()][nearUserList.get(otherClusterIndex2).getAreaInnerId()];
        } else {
            //ATSP按照方向相连 ，A->B D->C  则 A->C D->B
            addDis1 = dis[nowUserList.get(firstClusterIndex1).getAreaInnerId()][nearUserList.get(otherClusterIndex2).getAreaInnerId()] +
                    dis[nearUserList.get(otherClusterIndex1).getAreaInnerId()][nowUserList.get(firstClusterIndex2).getAreaInnerId()];
        }

        return addDis1 - removeDis;
    }


    /**
     * date 2025/02/21
     *
     * @return {@link List }<{@link UserAllocation }>
     */
    private List<UserAllocation> joinCluster(int firstClusterIndex1, int firstClusterIndex2, int otherClusterIndex1, int otherClusterIndex2, ClusterNearInfo minCluster) {
        List<UserAllocation> nowUserList = minCluster.getNowUserList();
        List<UserAllocation> nearUserList = minCluster.getNearUserList();
        if (firstClusterIndex1 < firstClusterIndex2) {
            return mergeOneCluster(firstClusterIndex1, firstClusterIndex2, otherClusterIndex1, otherClusterIndex2, nearUserList, nowUserList);
        } else {
            return mergeOneCluster(firstClusterIndex2, firstClusterIndex1, otherClusterIndex2, otherClusterIndex1, nearUserList, nowUserList);
        }
    }


    private List<UserAllocation> atspJoin(int firstClusterIndex1, int firstClusterIndex2,
                                          int otherClusterIndex1, int otherClusterIndex2,
                                          ClusterNearInfo minCluster) {
        // 获取两个环形列表（格式：[A,B,C,A] 和 [D,E,F,D]）
        List<UserAllocation> nowUserList = minCluster.getNowUserList();  // ATSP1
        List<UserAllocation> nearUserList = minCluster.getNearUserList(); // ATSP2

        List<UserAllocation> newPath = new ArrayList<>();
        int sizeA = nowUserList.size() ; // 实际环形长度（排除尾部重复点）
        int sizeB = nearUserList.size() ;

        // 1. 起始点：ATSP1的起始节点
        newPath.add(nowUserList.get(firstClusterIndex1));

        // 2. 逆向遍历ATSP2：从 otherClusterIndex2 到 otherClusterIndex1
        int current = otherClusterIndex2;
        do {
            UserAllocation lastPoint = newPath.get(newPath.size() - 1); // 获取当前路径的最后一个节点（即上一个节点）
            UserAllocation userAllocation = nearUserList.get(current);
            if (lastPoint.getAreaInnerId() != userAllocation.getAreaInnerId()) {
                newPath.add(userAllocation);
            }
            if (current == otherClusterIndex1) break; // 到达目标节点时停止
            current = (current + 1) % sizeB;  // 逆向遍历
        } while (true);

        // 3. 逆向遍历ATSP1：从 firstClusterIndex2 到 firstClusterIndex1的前一个节点
        current = firstClusterIndex2;
        do {
            // 当接近起始点时停止（避免重复添加起始点）
            if (current == firstClusterIndex1) break;
            UserAllocation lastPoint = newPath.get(newPath.size() - 1); // 获取当前路径的最后一个节点（即上一个节点）
            UserAllocation userAllocation = nowUserList.get(current);
            if (lastPoint.getAreaInnerId() != userAllocation.getAreaInnerId()) {
                newPath.add(userAllocation);
            }
            current = (current + 1) % sizeA;  // 逆向遍历
        } while (true);

        // 4. 闭环：显式连接回起点（可选）
         newPath.add(nowUserList.get(firstClusterIndex1));

        return newPath;
    }


    List<UserAllocation> mergeOneCluster(int firstClusterIndex1, int firstClusterIndex2, int otherClusterIndex1,
                                         int otherClusterIndex2, List<UserAllocation> nearUserList, List<UserAllocation> nowUserList) {
        List<UserAllocation> sum = new ArrayList<>();
        sum.addAll(nowUserList.subList(0, firstClusterIndex1 + 1));
        if (otherClusterIndex1 < otherClusterIndex2) { //如果与小的相连，则从小的向前
            for (int i = otherClusterIndex1; i >= 0; i--) {
                sum.add(nearUserList.get(i));
            }
            for (int i = nearUserList.size() - 2; i >= otherClusterIndex2; i--) {
                sum.add(nearUserList.get(i));
            }
        } else {
            for (int i = otherClusterIndex1; i < nearUserList.size() - 1; i++) {
                sum.add(nearUserList.get(i));
            }

            for (int i = 0; i <= otherClusterIndex2; i++) {
                sum.add(nearUserList.get(i));
            }
        }
        if (firstClusterIndex2 == nowUserList.size() - 1) {
            //如果是最后一个点，则倒序加入
            for (int i = nowUserList.size() - 2; i > firstClusterIndex1; i--) {
                sum.add(nowUserList.get(i));
            }
        } else {
            //如果不是最后一个点，则正序加入
            for (int i = firstClusterIndex2; i < nowUserList.size() - 1; i++) {
                sum.add(nowUserList.get(i));
            }
        }
        //闭合
        sum.add(nowUserList.get(0));
        return sum;
    }


    private List<UserAllocation> handleOneCluster(Cluster cluster, int[][] dis) {
        //深度拷贝一份List的数据
        List<UserAllocation> baseClients = new ArrayList<>();
        double baseOpt = Double.MAX_VALUE;
        for (UserAllocation client : cluster.getClients()) {
            Spindle sPindle = new Spindle(cluster.getClients(), client.getAreaInnerId());
            Map<String, Object> map = getOneABIADis(sPindle, dis);
            if(map.size() == 0){
                continue;
            }
            List<UserAllocation> oneBase = (List<UserAllocation>) map.get("clients");
            double result = (double) map.get("baseDis");
            if (result < baseOpt) {
                baseOpt = result;
                baseClients = oneBase;
            }
        }
        return baseClients;
    }


    private Map<String, Object> getOneABIADis(Spindle sPindle, int[][] dis) {
        Map<String, Object> map = new HashMap<>();
        double bestDis = Double.MAX_VALUE;
        for (int z = 0; z < 4; z++) {
            List<UserAllocation> noneClients = new ArrayList<>();
            AngularBisectorService angularBisectorService = new AngularBisectorService(dis, sPindle, z);
            if (sPindle.getWarehouse().getUserLocation().x == sPindle.getLeftPoint().x && sPindle.getWarehouse().getUserLocation().y == sPindle.getLeftPoint().y) {
                continue;
            }
            if (sPindle.getWarehouse().getUserLocation().x == sPindle.getRightPoint().x && sPindle.getWarehouse().getUserLocation().y == sPindle.getRightPoint().y) {
                continue;
            }
            if (Double.isNaN(sPindle.getMidPoint().x)) {
                continue;
            }
            double value = angularBisectorService.planPathWithCommon(noneClients, Constant.NONE);
            if (value <= bestDis && value != 0) {
                bestDis = value;
                map.put("clients", noneClients);
                map.put("baseDis", bestDis);
            }
        }

        return map;
    }


}
