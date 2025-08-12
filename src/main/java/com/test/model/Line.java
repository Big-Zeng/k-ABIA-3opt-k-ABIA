package com.test.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author zxf
 * @Date 2025/2/19 18:24
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Line {


    private Point start;

    private Point end;

}
