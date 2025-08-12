package com.test.service.ACO1.MMAS;

/**
 * @Author zxf
 * @Date 2025/7/29 10:27
 */
public class City {
    final int id;
    final double x;
    final double y;

    public City(int id, double x, double y) {
        this.id = id;
        this.x = x;
        this.y = y;
    }

    public double distanceTo(City other) {
        double dx = this.x - other.x;
        double dy = this.y - other.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    @Override
    public String toString() {
        return "City " + id;
    }
}