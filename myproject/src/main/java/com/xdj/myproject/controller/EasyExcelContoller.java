package com.xdj.myproject.controller;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.fastjson.JSON;
import com.xdj.myproject.bean.Demo;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

@Controller
@Log4j2
class EasyExcelContoller {

    @RequestMapping("contextLoads")
    void contextLoads(HttpServletResponse response) throws IOException {
//         这里注意 有同学反应使用swagger 会导致各种问题，请直接用浏览器或者用postman
//        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
//        response.setCharacterEncoding("utf-8");
//        // 这里URLEncoder.encode可以防止中文乱码 当然和easyexcel没有关系
//        String fileName = URLEncoder.encode("C:\\test.xlsx", "UTF-8").replaceAll("\\+", "%20");
//        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
//
//        List<Demo> list = new ArrayList<>();
//        for (int i = 0; i < 10; i++) {
//            Demo demo = new Demo();
//            demo.setSno(i);
//            demo.setSname("data" + i);
//            list.add(demo);
//        }
//
//        EasyExcel.write(response.getOutputStream(), Demo.class).sheet("学生列表").doWrite(list);

        List<Demo> list1 = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Demo demo = new Demo();
            demo.setSno(String.valueOf(i));
            demo.setSname("data" + i);
            list1.add(demo);
        }
        String filename = "C:/Users/mi/Desktop/test.xlsx";
        EasyExcel.write(filename, Demo.class).sheet("学生列表").doWrite(list1);


        String fileName = "demo.xlsx";
        // 这里 需要指定读用哪个class去读，然后读取第一个sheet 文件流会自动关闭
        // 参数一：读取的excel文件路径
        // 参数二：读取sheet的一行，将参数封装在DemoData实体类中
        // 参数三：读取每一行的时候会执行DemoDataListener监听器
        EasyExcel.read(fileName, Demo.class, new DemoDataListener()).sheet().doRead();

        List<Demo> list = EasyExcel.read()
                .file("C:/Users/mi/Desktop/test.xlsx")
                .password("")
                .autoCloseStream(true)
                .excelType(ExcelTypeEnum.XLSX)
                .sheet("0")
                .head(Demo.class).doReadSync();

    }
}

/*
*编写监听器
 */
@Log4j2
class DemoDataListener extends AnalysisEventListener<Demo> {
    List<Demo> list = new ArrayList<Demo>();

    /**
     * 如果使用了spring,请使用这个构造方法。每次创建Listener的时候需要把spring管理的类传进来
     */
    public DemoDataListener() {}
    /**
     * 这个每一条数据解析都会来调用
     *
     * @param data
     * @param context
     */
    @Override
    public void invoke(Demo data, AnalysisContext context) {
        log.info("解析到一条数据:{}",JSON.toJSONString(data));
        list.add(data);
    }
    /**
     * 所有数据解析完成了 都会来调用
     *
     * @param context
     */
    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
//        System.out.println(JSON.toJSONString(list));
    }
}