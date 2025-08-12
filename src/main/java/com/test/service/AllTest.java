package com.test.service;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author zxf
 * @Date 2025/3/5 8:57
 */
public class AllTest {


    public static void main(String[] args) {

        List<int[]> rte = testMethod(0, 9, 4, 10);



    }
    private static List<int[]> testMethod(Integer nearClusterId, Integer otherClusterId, Integer sizeA, Integer sizeB) {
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
                        (otherClusterId - 1 + sizeB) % sizeB,
                        otherClusterId
                });

                add(new int[]{
                        (nearClusterId - 1 + sizeA) % sizeA,
                        nearClusterId,
                        (otherClusterId - 1 + sizeB) % sizeB,
                        otherClusterId
                });

                add(new int[]{
                        (nearClusterId - 1 + sizeA) % sizeA,
                        nearClusterId,
                        otherClusterId,
                        (otherClusterId + 1) % sizeB
                });
            }
        };
    }

}
