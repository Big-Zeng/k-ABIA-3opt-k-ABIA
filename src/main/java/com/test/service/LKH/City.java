package com.test.service.LKH;

/**
 * @Author zxf
 * @Date 2025/7/29 16:15
 */
public class City {
    int id;
    double x, y;

    public City(int id, double x, double y) {
        this.id = id;
        this.x = x;
        this.y = y;
    }

    double distanceTo(City other) {
        return Math.hypot(x - other.x, y - other.y);
    }
}