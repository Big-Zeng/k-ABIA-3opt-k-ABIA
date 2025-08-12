package com.test.service;

import com.test.common.MDSCoordinateCalculator;
import com.test.model.Point;
import com.test.model.UserAllocation;
import io.github.lmores.tsplib.TsplibArchive;
import io.github.lmores.tsplib.atsp.AtspInstance;
import io.github.lmores.tsplib.tsp.TspInstance;

import java.io.File;
import java.io.IOException;
import java.util.*;

import static com.test.service.ExperimentalVersion2.*;

/**
 * @Author zxf
 * @Date 2025/8/1 23:55
 */
public class Test2 {
    public static final Map<String, Integer> map = new HashMap<String, Integer>() {
        {
            put("eil101.tsp", 629);
            put("kroA150.tsp", 26524);
            put("ali535.tsp", 202339);
            put("bier127.tsp", 118282);
            put("brg180.tsp", 1950);
            put("ch130.tsp", 6110);
            put("pr264.tsp", 49135);
            //  put("fl1577.tsp", 22249);
            // put("rl1889.tsp", 316536);
            put("d493.tsp", 35002);
            put("d1291.tsp", 50801);
            put("fl417.tsp", 11861);
            put("gr431.tsp", 171414);
            put("gr666.tsp", 294358);
            // put("kroA200.tsp", 29368);
            put("lin318.tsp", 42029);
            put("p654.tsp", 34643);
            put("pr226.tsp", 80369);
            put("pr299.tsp", 48191);
            put("rat783.tsp", 8806);
            put("rd400.tsp", 15281);
            //put("rl1304.tsp", 252948);
            //  put("rl1323.tsp", 270199);

            put("si535.tsp", 48450);
            put("si1032.tsp", 92650);
            put("u724.tsp", 41910);
            put("pr439.tsp", 107217);


            //  put("eil51.tsp", 426);
            //  put("a280.tsp", 2579);

            //     put("att532.tsp", 27686);

//           put("ch150.tsp", 6528);
//           put("d198.tsp", 15780);

            // put("d657.tsp", 48912);

//            put("rl1889.tsp", 316536);
//            put("eil101.tsp", 629);

//            put("gil262.tsp", 2378);
//            put("gr137.tsp", 69853);
//            put("gr202.tsp", 40160);
//            put("gr229.tsp", 134602);

//
//            put("gr120.tsp", 6942);
//            put("kroA150.tsp", 26524);

//            put("kroB150.tsp", 26130);
//            put("kroB200.tsp", 29437);

//            put("linhp318.tsp", 41345);

            //  put("pr107.tsp", 44303);
//
//            put("pr124.tsp", 59030);
//            put("pr136.tsp", 96772);
//            put("pr144.tsp", 58537);
//            put("pr152.tsp", 73682);

//            put("pr264.tsp", 49135);

            //  put("pr439.tsp", 107217);
//            put("pr1002.tsp", 259045);
//
//            put("rat195.tsp", 2323);
//             put("rat575.tsp", 6773);

            //   put("rd100.tsp", 7910); //有坐标

//            put("si175.tsp", 21407);
//

//            put("ts225.tsp", 126643);
//            put("tsp225.tsp", 3916);
//            put("u159.tsp", 42080);
            //    put("u574.tsp", 36905);

//            put("u1060.tsp", 224094);
//            put("u1432.tsp", 152970);
//           put("vm1084.tsp", 239297);
//           put("ftv170.atsp", 2755);
//            put("kro124p.atsp", 36230);
//            put("rbg323.atsp", 1326);
//            put("rbg358.atsp", 1163);
//            put("rbg403.atsp", 2465);
//            put("rbg443.atsp", 2720);
//            put("ft70.atsp", 38673);
//            put("ft53.atsp", 6905);
//            put("br17.atsp", 39);
//            put("ftv33.atsp", 1286);
//            put("ftv35.atsp", 1473);
//            put("ftv38.atsp", 1530);
//            put("p43.atsp", 5620);
//            put("ftv44.atsp", 1613);
//            put("ftv47.atsp", 1776);
//            put("ry48p.atsp", 14422);
//            put("ftv55.atsp", 1608);
//            put("ftv64.atsp", 1839);
//            put("ftv70.atsp", 1950);

            // put("d2103.tsp", 80450);

        }
    };
    public static void main(String[] args) {
        map.forEach((k, v) -> {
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
            // calculateGA(userAllocations, dis, v, k);

            //使用ACO改进算法计算
            //   ACOMain(nodeCoords, dis, k, v);

            //使用3-OPT+自适应负增益松弛机制+混合候选集策略
            // ImprovedLKH.start(dis);
//            LKHJ lkhj = new LKHJ(dis, new Random());
//            lkhj.solve();

            //进行ABIA-改进版计算
            //  if (flag == 1) {
            try{
                calculateImportABIA(userAllocations, dis, v, k, dimension);
            }
            catch (Exception e) {
                System.out.println("文件读取错误，使用MDS计算坐标" + instanceName);
            }

            // }

            //计算ABIA-不使用3opt
            importABIAWithout3Opt(userAllocations, dis, v, k, dimension);

            //普通ABIA计算
            //   calculateABIA(userAllocations, dis, v, k, dimension);


        });
    }

}
