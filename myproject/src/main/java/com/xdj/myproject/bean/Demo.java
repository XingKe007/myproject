package com.xdj.myproject.bean;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.alibaba.excel.annotation.format.NumberFormat;
import lombok.Data;

import java.util.Date;

@Data
public class Demo {

    @ExcelProperty("学生编号")
    private String sno;

    @ExcelProperty("学生姓名")
    private String sname;

    @DateTimeFormat("yyyy年MM月dd日 HH时mm分ss秒")
    @ExcelProperty("日期标题")
    private Date date;

    //用百分比表示
    @NumberFormat("#.##%")
    @ExcelProperty("数字标题")
    private Double doubleData;

}