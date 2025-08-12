package com.test.service.LKH;

import com.test.common.MDSCoordinateCalculator;
import com.test.model.Point;
import com.test.model.UserAllocation;
import io.github.lmores.tsplib.TsplibArchive;
import io.github.lmores.tsplib.atsp.AtspInstance;
import io.github.lmores.tsplib.tsp.TspInstance;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

import static com.test.service.ExperimentalVersion2.evalXy;

/**
 * @Author zxf
 * @Date 2025/7/31 17:56
 */
public class LKHMain {


    public static void main(String[] args) {
        String k = "pr439.tsp";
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
            //对UserAllocation深拷贝
            //进行tsp计算
            //  calculateGA(userAllocations, dis, v, k);

            //使用ACO改进算法计算

        LKHJ lkhj = new LKHJ(dis, new Random());
        lkhj.solve();
            //使用3-OPT+自适应负增益松弛机制+混合候选集策略
            // ImprovedLKH.start(dis);
//            LKHJ lkhj = new LKHJ(dis, new Random());
//            lkhj.solve();

            //进行ABIA-改进版计算
            //  if (flag == 1) {
            // calculateImportABIA(userAllocations, dis, v, k, dimension);
            // }

            //计算ABIA-不使用3opt
            //importABIAWithout3Opt(userAllocations, dis, v, k, dimension);

            //普通ABIA计算
            //   calculateABIA(userAllocations, dis, v, k, dimension);






    }

}
