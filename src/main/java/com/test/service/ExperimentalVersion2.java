package com.test.service;

import com.alibaba.fastjson.JSON;
import com.test.common.MDSCoordinateCalculator;
import com.test.model.Point;
import com.test.model.Spindle;
import com.test.model.UserAllocation;
import com.test.service.ACO1.AdaptiveACO;
import com.test.service.ACO1.AdaptiveACO2;
import com.test.service.GA.GeneticAlgorithm;
import com.test.service.LKH.LKHJ;
import com.test.service.Opt.ATSP3optForABIA;
import com.test.service.Opt.TestATSPOpt;
import com.test.service.Opt.Tsp3OptForABIA;
import io.github.lmores.tsplib.TsplibArchive;
import io.github.lmores.tsplib.atsp.AtspInstance;
import io.github.lmores.tsplib.tsp.TspInstance;
import lombok.SneakyThrows;
import org.apache.commons.lang.SerializationUtils;

import java.io.*;
import java.util.*;

import static com.test.common.readTSPData.evalXy;
import static com.test.common.readTSPData.removeSpaceData;
import static com.test.controller.TSPTestController.formatDouble1;
import static com.test.controller.TSPTestController.getOneABIADis;
import static com.test.service.ATspService.printInfo;

/**
 * @Author zxf
 * @Date 2025/3/5 19:56
 */
public class ExperimentalVersion2 {


    //利用一个map存储文件名和最优解

    public static final Map<String, Integer> map = new HashMap<String, Integer>() {
        {
// put("eil101.tsp", 629);
//         put("kroA150.tsp", 26524);
    //  put("ali535.tsp", 202339);
//    put("bier127.tsp", 118282);
     //  put("brg180.tsp", 1950);
     //  put("ch130.tsp", 6110);
//         put("pr264.tsp", 49135);
         //   put("fl1577.tsp", 22249);
          //  put("rl1889.tsp", 316536);
       //   put("d493.tsp", 35002);
//            put("d1291.tsp", 50801);
       //   put("fl417.tsp", 11861);
     // put("gr431.tsp", 171414);
//            put("gr666.tsp", 294358);
     //   put("kroA200.tsp", 29368);
  //put("lin318.tsp", 42029);
//         //   put("p654.tsp", 34643);
 //put("pr226.tsp", 80369);
   //     put("pr299.tsp", 48191);
  //put("rat783.tsp", 8806);
       // put("rd400.tsp", 15281);
//            //put("rl1304.tsp", 252948);
 //  put("rl1323.tsp", 270199);
//          //  put("si535.tsp", 48450);
  // put("pr1002.tsp", 259045);
            //put("u724.tsp", 41910);
      //    put("pr439.tsp", 107217);
         //   put("pcb442.tsp", 50778);


       //  put("ftv170.atsp", 2755);
       //  put("kro124p.atsp", 36230);
            put("rbg323.atsp", 1326);
            put("rbg358.atsp", 1163);
            put("rbg403.atsp", 2465);
            put("rbg443.atsp", 2720);
//            put("ft70.atsp", 38673);
//            put("ftv70.atsp", 1950);
//            put("ft53.atsp", 6905);

           // put("kroA100.tsp", 22141);
           // put("eil76.tsp", 538);

            //put("st70.tsp", 675);
         //   put("berlin52.tsp", 7542);

          //  put("tsp225.tsp", 3916);


            //put("eil51.tsp", 426);
         //  put("a280.tsp", 2579);

      //     put("att532.tsp", 27686);

//           put("ch150.tsp", 6528);
      // put("d198.tsp", 15780);

           // put("d657.tsp", 48912);

//            put("rl1889.tsp", 316536);
//            put("eil101.tsp", 629);

    //       put("gil262.tsp", 2378);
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
      //   put("pr1002.tsp", 259045);
//
//            put("rat195.tsp", 2323);
//             put("rat575.tsp", 6773);

          //   put("rd100.tsp", 7910); //有坐标

//            put("si175.tsp", 21407);
//

         //  put("ts225.tsp", 126643);
//            put("tsp225.tsp", 3916);
//            put("u159.tsp", 42080);
     //  put("u574.tsp", 36905);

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
        }
    };




    @SneakyThrows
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
    //  calculateGA(userAllocations, dis, v, k);

            //进行ABIA-改进版计算
   calculateImportABIA(userAllocations, dis, v, k, dimension);

            //计算ABIA-不使用3opt
    //    importABIAWithout3Opt(userAllocations, dis, v, k, dimension);

            //普通ABIA计算
      //  calculateABIA(userAllocations, dis, v, k, dimension);


        });
    }

    public static void ACOMain(double[][] nodeCoords, int[][] dis, String instanceName, int bestValue) {
        // AdaptiveACO2 adaptiveACO = new AdaptiveACO2();
        int time = 50;
        double sumTime = 0;
        double maxValue = Double.MAX_VALUE;
        double averageDis = 0;
        List<Double> everyTimeLength = new ArrayList<>();
        for (int i = 0; i < time; i++) {
            long start = System.currentTimeMillis();
            AdaptiveACO2 adaptiveACO = new AdaptiveACO2();
            double value = adaptiveACO.start(nodeCoords, dis);
//            AdaptiveACO adaptiveACO = new AdaptiveACO(nodeCoords, 201, dis);
//            double value = adaptiveACO.run();
            long end = System.currentTimeMillis();
            sumTime += (end - start);
            averageDis += value;
            if (value <= maxValue && value != 0) {
                maxValue = value;
            }
            everyTimeLength.add(value);
        }
        printInfo(sumTime / time, maxValue, averageDis / time, bestValue, "AACO_LST", instanceName, everyTimeLength);

    }



    public static double[][] evalXy(File file,int dimension) {
        InputStreamReader streamReader = null;
        BufferedReader bufferedReader;
        double[][] nodeCoords = new double[dimension][2];

        try {
            InputStream IS =  new FileInputStream(file);
            streamReader = new InputStreamReader(IS);
            bufferedReader = new BufferedReader(streamReader);
            String str = "";
            int i = 0;
            while ((str = bufferedReader.readLine()) != null) {
                String[] strings = str.split(" ");
                List<String> datas = removeSpaceData(strings);
                nodeCoords[i][0] = Double.valueOf(datas.get(0));
                nodeCoords[i][1] = Double.valueOf(datas.get(1));
                i++;
            }
            bufferedReader.close();
            streamReader.close();
        } catch (IOException e) {
            System.out.println(e.toString());
        }
        return nodeCoords;
    }


    private static void calculateABIA(List<UserAllocation> points, int[][] dis, Integer v, String k, int dimension) {
        List<UserAllocation> test2 = (List<UserAllocation>)SerializationUtils.clone(new ArrayList<>(points));
        double sumTime = 0;
        double maxValue = Double.MAX_VALUE;
        int time = 50;
        double averageDis = 0;
        List<Double> everyTimeLength = new ArrayList<>();
        for (int i = 0; i < time; i++) {
            long start = System.currentTimeMillis();
            double value = onePointABIA(test2, dis, dimension);
            long end = System.currentTimeMillis();
            sumTime += (end - start);
            averageDis += value;
            if (value <= maxValue && value != 0) {
                maxValue = value;
            }
            everyTimeLength.add(value);
        }

        printInfo(sumTime / time, maxValue, averageDis / time, Double.valueOf(v), "ABIA", k, everyTimeLength);
    }


    private static double onePointABIA(List<UserAllocation> points, int[][] dis, int dimension) {
        double maxValue = Double.MAX_VALUE;
        for (int i = 0; i < dimension; i++) {
            Spindle sPindle = new Spindle(points, i);
            List<UserAllocation> clients = new ArrayList<>();
            double value = getOneABIADis(sPindle, dis, clients);
            if (value <= maxValue && value != 0) {
                maxValue = value;
            }
        }
        return maxValue;
    }

    //  #region UserGA

    public static void calculateGA(List<UserAllocation> userAllocations, int[][] dis, int bestDis, String instanceName) {

        List<UserAllocation> test1 = (List<UserAllocation>) SerializationUtils.clone(new ArrayList<>(userAllocations));
        double sumTime = 0;
        double sumLength = 0;
        double minLength = Double.MAX_VALUE;
        List<Double> everyTimeLength = new ArrayList<>();
        int times = 50;
        for (int j = 0; j < times; j++) {
            long start = System.currentTimeMillis();
            List<UserAllocation> userAllocations1 = UserGA(dis, test1);
            long end = System.currentTimeMillis();
            long time = (end - start);
            sumTime += time;
            double value = ATspService.readAllDis(userAllocations1, dis);
            sumLength += value;
            if (value < minLength) {
                minLength = value;
            }
            everyTimeLength.add(value);
        }
        printInfo(sumTime / times, minLength, sumLength / times, Double.valueOf(bestDis), "GA", instanceName, everyTimeLength);
    }


    private static List<UserAllocation> UserGA(int[][] distances, List<UserAllocation> userAllocations) {
        GeneticAlgorithm ga = GeneticAlgorithm.getInstance();
        int[] best;
        //ga.setMaxGeneration(5000);
        ga.setAutoNextGeneration(true);

        best = ga.tsp(distances);

        //System.out.print("best path:");

        return sort(userAllocations, ga.getBestIndivial());
    }

    private static List<UserAllocation> sort(List<UserAllocation> userAllocations, int[] best) {
        List<UserAllocation> userAllocations1 = new ArrayList<>();

        for (int i : best) {
            for (UserAllocation userAllocation : userAllocations) {
                if (userAllocation.getAreaInnerId() == i) {
                    userAllocations1.add(userAllocation);
                    break;
                }
            }
        }
        for (UserAllocation userAllocation : userAllocations) {
            if (userAllocation.getAreaInnerId() == best[0]) {
                userAllocations1.add(userAllocation);
                break;
            }
        }


        return userAllocations1;
    }


    //#endregion

    public static void importABIAWithout3Opt(List<UserAllocation> userAllocations, int[][] dis, int bestDis,
                                             String instanceName, int dimension) {
        List<UserAllocation> test2 = (List<UserAllocation>)SerializationUtils.clone(new ArrayList<>(userAllocations));

        double sumTime = 0;
        double sumLength = 0;
        double minLength = Double.MAX_VALUE;
        int times = 50;
        int tspType = 1;

        if (instanceName.contains("atsp")) {
            tspType = 2;
        }
        List<Double> everyTimeLength = new ArrayList<>();
        int cluserSize = Math.round(dimension / 100f);
        if (cluserSize == 0) {
            cluserSize = 1;
        }
        //  cluserSize = 2;
        for (int j = 0; j < times; j++) {
            long start = System.currentTimeMillis();
            ImproveABIA improveABIA = new ImproveABIA();
            List<UserAllocation> resultUser = improveABIA.center(test2, dis, tspType, cluserSize);
            long end = System.currentTimeMillis();
            long time = (end - start);
            sumTime += time;
            double value = ATspService.readAllDis(resultUser, dis);
            sumLength += value;
            if (value < minLength) {
                minLength = value;
            }
            everyTimeLength.add(value);

        }
        printInfo(sumTime / times, minLength, sumLength / times, Double.valueOf(bestDis), "ABIA_import_no_3opt", instanceName, everyTimeLength);

    }


    /**
     * k-ABIA-3opt
     * date 2025/08/12
     */
    public static void calculateImportABIA(List<UserAllocation> userAllocations, int[][] dis, int bestDis,
                                           String instanceName, int dimension) {
        List<UserAllocation> test2 = (List<UserAllocation>)SerializationUtils.clone(new ArrayList<>(userAllocations));
        double sumTime = 0;
        double sumLength = 0;
        double minLength = Double.MAX_VALUE;
        int times = 50;
        int tspType = 1;
        if (instanceName.contains("atsp")) {
            tspType = 2;
        }
        List<Double> everyTimeLength = new ArrayList<>();
        int cluserSize = Math.round(dimension / 100f);
        if (cluserSize == 0) {
            cluserSize = 1;
        }
        for (int j = 0; j < times; j++) {
            long start = System.currentTimeMillis();
            ImproveABIA improveABIA = new ImproveABIA();
            List<UserAllocation> resultUser = improveABIA.center(test2, dis, tspType, cluserSize);
            UserAllocation[] changeUser = new UserAllocation[resultUser.size() - 1];
            for (int i = 0; i < resultUser.size() - 1; i++) {
                changeUser[i] = resultUser.get(i);
            }

            if (tspType == 1) {
                int sum = ATspService.readAllDis(resultUser, dis);
                Tsp3OptForABIA.tsp3Opt(changeUser, dis, sum);
            } else {
               changeUser = ATSP3optForABIA.OPT3Optimization(changeUser, dis);
            }

            long end = System.currentTimeMillis();
            long time = (end - start);
            sumTime += time;


            List<UserAllocation> mergeStartPointUser = new ArrayList<>();
            for (UserAllocation userAllocation : changeUser) {
                mergeStartPointUser.add(userAllocation);
            }
            mergeStartPointUser.add(changeUser[0]);
            double value = ATspService.readAllDis(mergeStartPointUser, dis);
            sumLength += value;
            if (value < minLength) {
                minLength = value;
            }
            everyTimeLength.add(value);
        }
        printInfo(sumTime / times, minLength, sumLength / times, Double.valueOf(bestDis), "ABIA_import", instanceName, everyTimeLength);

    }

    @SneakyThrows
    public static void printInfo(double avgTime, double minDis, double avgDis,
                                 double optDis, String name, String instanceName, List<Double> everyTimeLength) {

        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(name + " :" + instanceName + "平均用时：" + formatDouble1(avgTime) + "(ms)");
        stringBuilder.append("\n");
        double bilv = ((Double.valueOf(avgDis) / optDis) - 1) * 100;
        stringBuilder.append(name + " :" + instanceName + "平均长度：" + formatDouble1(avgDis) + "+(" + formatDouble1(bilv) + "%)");
        stringBuilder.append("\n");
        bilv = ((Double.valueOf(minDis) / optDis) - 1) * 100;
        stringBuilder.append(name + " :" + instanceName + "最短" + formatDouble1(minDis) + "+(" + formatDouble1(bilv) + "%)");
        //写入最差的长度
        stringBuilder.append("\n");
        everyTimeLength.stream().max(Comparator.naturalOrder()).ifPresent(maxLength -> {
            double maxBilv = ((maxLength / optDis) - 1) * 100;
            stringBuilder.append(name + " :" + instanceName + "最长" + formatDouble1(maxLength) + "+(" + formatDouble1(maxBilv) + "%)");
            stringBuilder.append("\n");
        });
        //写入每次的长度
        stringBuilder.append(name + " :" + instanceName + "每次长度：" + JSON.toJSONString(everyTimeLength));


        String path = "output3/" + name + instanceName + ".txt";
        //把stringBuilder的内容写入文件,如果文件存在则在后面写入
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {
            writer.write(stringBuilder.toString());
            writer.newLine();
        }

        System.out.println(stringBuilder.toString());

    }
}
