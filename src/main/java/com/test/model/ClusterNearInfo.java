package com.test.model;

import lombok.Data;

import java.util.List;

/**
 * @Author zxf
 * @Date 2025/2/20 18:17
 */
@Data
public class ClusterNearInfo {


    //当前簇的离最近的客户点
    private UserAllocation nowUser;

    //最近簇的离最近的客户点
    private UserAllocation nearUser;

    private List<UserAllocation> nowUserList;

    private List<UserAllocation> nearUserList;


    //当前簇的离最近的客户点的id
    private Integer nearClusterId;

    //最近簇的离最近的客户点的id
    private Integer otherClusterId;


    private double minDis = Double.MAX_VALUE;

}
