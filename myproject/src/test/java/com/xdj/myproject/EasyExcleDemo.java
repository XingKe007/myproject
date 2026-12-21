package com.xdj.myproject;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.xdj.myproject.bean.XdjUser;
import com.xdj.myproject.mapper.UserMapper_plus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.util.List;

@SpringBootTest
public class EasyExcleDemo {
//    @Autowired
//    UserMapper_plus userMapper_plus;


    @Test
    void contextLoads() throws IOException {
        // 这里注意 有同学反应使用swagger 会导致各种问题，请直接用浏览器或者用postman
//        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
//        response.setCharacterEncoding("utf-8");
//        // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
//        String fileName = URLEncoder.encode("C:\\test.xlsx", "UTF-8").replaceAll("\\+", "%20");
//        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
//        PageHelper.startPage(1,2);
//        //startPage后紧跟的这个查询就是分页查询
//        List<XdjUser> userBeanList = userMapper_plus.selectList(null);
//        PageInfo pageInfo = new PageInfo<>(userBeanList);
//        userBeanList.stream().forEach(System.out::println);
//        System.out.println(pageInfo);

    }
}
