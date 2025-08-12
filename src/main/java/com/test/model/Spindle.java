/**
 * @author zxf2015年8月3日
 */
package com.test.model;



import lombok.Data;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;


/**
 * @author zxf2015年8月3日
 */
@Data
public class Spindle {
    private List<UserAllocation> clients = new ArrayList<>();
    public  UserAllocation warehouse;

    private Point leftPoint;//左边界点
    private Point rightPoint;//右边界点
    private Point keyPoint;
    private Point midPoint ; //
    public  int warehouseFlag;
    public int farPointFlag;
    public double disLength; //路程长

    private int[] opts;

    private Line angleLine; //角平分线

    public int[] getOpts() {
        return opts;
    }

    public void setOpts(String[] opts) {
        int[] optI = new int[opts.length];
        for (int i = 0; i < opts.length; i++) {
            optI[i] = Integer.valueOf(opts[i].trim()) - 1;//-1
        }
        this.opts = optI;
    }



    public UserAllocation getWarehouse() {

        return warehouse;
    }

    public Spindle(){

    }

    public Spindle(List<UserAllocation> userAllocations, double disLength) {
        this.clients = userAllocations;
        this.disLength = disLength;
    }

    public Spindle(List<UserAllocation> userAllocations, int warehouse) {
        this.clients = userAllocations;
        this.warehouseFlag = warehouse;
        this.warehouse = com.test.common.Constant.getUserByAreaInnerId(userAllocations, warehouse);
    }

    public List<Point> getKeyPoints(){
        List<Point> points = new ArrayList<>();
        /*keyPoint.name = "key";
        leftPoint.name = "left";
        rightPoint.name = "right";
        midPoint.name = "mid";
        warehouse.getUserLocation().name = "start";*/
       /* System.out.println(getRotateAngle(leftPoint.x - warehouse.x,
                leftPoint.y - warehouse.y, midPoint.x - warehouse.x,
                midPoint.y - warehouse.y));*/
        /*System.out.println(getRotateAngle(rightPoint.x - warehouse.x,
                rightPoint.y - warehouse.y, midPoint.x - warehouse.x,
                midPoint.y - warehouse.y));*/
      /*  points.add(warehouse.getUserLocation());
        points.add(midPoint);
        points.add(keyPoint);
        points.add(leftPoint);
        points.add(rightPoint);*/
        return points;
    }


    /**
     * @param userAllocations 所有的客户坐标信息
     * @param a               用户点选的一个点
     * @param b               用户点选的另一个点
     */
    public Spindle(List<UserAllocation> userAllocations, Point a, Point b) {
        //1.找到距离a最近的点
        UserAllocation nearA = getNearPoint(userAllocations, a);
        //2.找到距离b最近的点
        UserAllocation nearB = getNearPoint(userAllocations, b);
        this.clients = userAllocations;
        //3.将A点设置为仓库起始点
        warehouse = nearA;
        warehouseFlag = nearA.getAreaInnerId();
        //4.将B点设置为最远点
        farPointFlag = nearB.getAreaInnerId();

        this.angleLine = new Line(a, b);
    }

    private UserAllocation getNearPoint(List<UserAllocation> userAllocations, Point a) {
        double min = Double.MAX_VALUE;
        UserAllocation near = null;
        for (UserAllocation userAllocation : userAllocations) {
            double dis = Math.sqrt(Math.pow(userAllocation.getUserLocation().getX() - a.x, 2) + Math.pow(userAllocation.getUserLocation().getY() - a.y, 2));
            if (dis < min) {
                min = dis;
                near = userAllocation;
            }
        }
        return near;
    }


}


