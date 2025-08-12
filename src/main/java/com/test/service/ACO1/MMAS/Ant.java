package com.test.service.ACO1.MMAS;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * @Author zxf
 * @Date 2025/7/29 10:28
 */
public class Ant {
    final int numCities;
    List<Integer> tour;
    boolean[] visited;
    double tourLength;
    private final Random random = new Random();
    private final MMAS_TSP_Solver solver;

    public Ant(int numCities, MMAS_TSP_Solver solver) {
        this.numCities = numCities;
        this.solver = solver;
        this.tour = new ArrayList<>(numCities);
        this.visited = new boolean[numCities];
    }

    public void buildTour() {
        tour.clear();
        Arrays.fill(visited, false);
        tourLength = 0;

        int startCity = random.nextInt(numCities);
        tour.add(startCity);
        visited[startCity] = true;

        int currentCity = startCity;
        while (tour.size() < numCities) {
            int nextCity = solver.selectNextCity(this, currentCity);
            tourLength += solver.distanceMatrix[currentCity][nextCity];
            tour.add(nextCity);
            visited[nextCity] = true;
            currentCity = nextCity;
        }
        // 回到起点
        tourLength += solver.distanceMatrix[tour.get(numCities - 1)][startCity];
    }

    public double buildGreedyTour(double[][] distanceMatrix){
        List<Integer> tour = new ArrayList<>();
        boolean[] visited = new boolean[numCities];
        tour.add(0);
        visited[0] = true;
        double length = 0;
        int current = 0;
        while(tour.size() < numCities) {
            int next = -1;
            double min_dist = Double.MAX_VALUE;
            for(int i=0; i<numCities; i++){
                if(!visited[i] && distanceMatrix[current][i] < min_dist) {
                    min_dist = distanceMatrix[current][i];
                    next = i;
                }
            }
            tour.add(next);
            visited[next] = true;
            length += min_dist;
            current = next;
        }
        length += distanceMatrix[tour.get(numCities-1)][0];
        return length;
    }
}
