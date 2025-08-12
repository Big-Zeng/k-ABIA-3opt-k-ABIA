package com.test.service.ACO1.MMAS;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author zxf
 * @Date 2025/7/29 10:31
 */
public class Main {
    public static void main(String[] args) {
        // --- 创建城市数据 ---
        // 这里使用一个经典的测试集：eil51的前20个城市作为示例
        List<City> cities = new ArrayList<>();
        cities.add(new City(0, 37, 52)); cities.add(new City(1, 49, 49));
        cities.add(new City(2, 52, 64)); cities.add(new City(3, 20, 26));
        cities.add(new City(4, 40, 30)); cities.add(new City(5, 21, 47));
        cities.add(new City(6, 17, 63)); cities.add(new City(7, 31, 62));
        cities.add(new City(8, 52, 33)); cities.add(new City(9, 51, 21));
        cities.add(new City(10, 42, 41)); cities.add(new City(11, 31, 32));
        cities.add(new City(12, 5, 25)); cities.add(new City(13, 12, 42));
        cities.add(new City(14, 36, 16)); cities.add(new City(15, 52, 41));
        cities.add(new City(16, 27, 23)); cities.add(new City(17, 17, 33));
        cities.add(new City(18, 13, 13)); cities.add(new City(19, 57, 58));


        // --- 配置并运行求解器 ---
        int antCount = 50;
        int maxIterations = 200;
        int candidateListSize = 15;

        MMAS_TSP_Solver solver = new MMAS_TSP_Solver(cities, antCount, maxIterations, candidateListSize);
        solver.solve();
    }
}
