package com.xdj.myproject.controller;

import com.alibaba.fastjson.JSONObject;
import com.xdj.myproject.utils.FTPUtil;
import jodd.util.ArraysUtil;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@RestController
public class FileHandle {

    @RequestMapping("upload")
    public JSONObject uploadScript(HttpServletRequest request) {
        MultipartHttpServletRequest servletRequest = (MultipartHttpServletRequest) request;
        MultipartFile mfile = servletRequest.getFile("file");
        JSONObject jsonObject = new JSONObject();
        if (mfile == null) {
            jsonObject.put("msg", "上传文件不能为空！");
            return jsonObject;
        }
        String filename = mfile.getOriginalFilename();
        String newFilenName;
        String uuid = UUID.randomUUID().toString();

        String[] split = filename.split("\\.");
        if (split == null || split.length == 0) {
            jsonObject.put("msg", "上传文件格式不对！");
            return jsonObject;
        }
        String type = split[split.length - 1];
        newFilenName = uuid + "." + type;

        String directoryPath = "C:\\Users\\mi\\java_file_test";

        File fileDir = new File(directoryPath);
        if (!fileDir.exists()) {
            //文件不存在 则先创建文件夹
            fileDir.mkdir();
        }
        log.info("路径是文件服务器地址的路径");
        try {
            FileUtils.copyInputStreamToFile(mfile.getInputStream(), new File(directoryPath, newFilenName));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        jsonObject.put("path", directoryPath);
        jsonObject.put("fielName", filename);
        jsonObject.put("newFileName", newFilenName);
        jsonObject.put("msg", "上传成功！");
        return jsonObject;
    }

    @RequestMapping("download")
    public JSONObject downloadScript(@RequestBody JSONObject jsonObject, HttpServletResponse response) {
        JSONObject result = new JSONObject();
        if (jsonObject == null) {
            result.put("msg", "接口編號不能爲空！");
            return result;
        }
        String apiNo = jsonObject.getString("apiNo");
        if (StringUtil.isEmpty(apiNo)) {
            result.put("msg", "接口編號不能爲空！");
            return result;
        }
        //通過apiNo去數據庫查詢要下載的文件的信息
        //..............省略
        //獲取文件路徑
        //..............省略

        String path = "C:\\Users\\mi\\java_file_test\\";
        String newFileName = "xxx.java";
        String fileName = "yyy.java";
        File file = new File(path + newFileName);
        try {
            FileUtils.copyInputStreamToFile(new FileInputStream(file), new File("", fileName));
        } catch (IOException e) {
            result.put("msg", "下載失敗！");
            e.printStackTrace();
            return result;
        }
        result.put("msg", "下載成功！");
        return result;
    }




    public String reflactionExecution(String requestParams) {
        Class clazz = null;
        log.info("獲取文件不要后綴");
        //數據看獲取到的文件名
        String className = "yyy.class";
        String path = "com.xdj.script" + className;
        log.info("目標文件權限定名稱：{}", path);
        Object obj = requestParams;
        try {
            clazz = Class.forName(path);
        } catch (ClassNotFoundException e) {

            try {
                log.info("沒有獲取到目標文件類，説明目標文件還未寫入到項目中。");
                log.info("將目標文件寫入到項目中再去，加載目標類，獲取目標類對象。");
                dynamicComplile();
                clazz = Class.forName(path);
            } catch (ClassNotFoundException ex) {
                throw new RuntimeException(ex);
            }
            throw new RuntimeException(e);
        }

        return requestParams;
    }

    public void dynamicComplile() {
        String scriptPatah = "";
        Integer scriptType = 1;
        String fileName = "";
        String newFileName = "";
        if (scriptType == 1 && fileName.endsWith(".java")) {
            File file = new File(scriptPatah + newFileName);
            String path = Thread.currentThread().getContextClassLoader().getResource("").getPath();
            //項目Java包路徑
            String javaDirectoryPath = path + "com.xdj.script";
            System.out.println("javaDirectoryPath=" + javaDirectoryPath);

            try {
                //如果文件路徑不存在則創建
                File filedir = new File(javaDirectoryPath);
                if (!filedir.exists()) {
                    filedir.mkdir();
                }
                FileUtils.copyInputStreamToFile(new FileInputStream(file), new File(javaDirectoryPath, fileName));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

    }











    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        String[] arr = sc.nextLine().split(" ");

        System.out.println(getResult(arr));
    }

    public static int getResult(String[] arr) {
        // 记录空位的友好度
        HashMap<Integer, Integer> ep = new HashMap<>();
        int friendShip = 0;
        // 从左向右遍历，记录每个空位左边的友好度
        for (int i = 0; i < arr.length; i++) {
            switch (arr[i]) {
                case "0":
                    ep.put(i, friendShip);
                    friendShip = 0;
                    break;
                case "1":
                    friendShip++;
                    break;
                case "2":
                    friendShip = 0;
                    break;
            }
        }

        friendShip = 0;
        int ans = 0;
        // 从右向左遍历，累加每个空位右边的友好度，这样就得到了每个空位的友好度，取最大值即可
        for (int i = arr.length - 1; i >= 0; i--) {
            switch (arr[i]) {
                case "0":
                    ans = Math.max(ans, ep.get(i) + friendShip);
                    friendShip = 0;
                    break;
                case "1":
                    friendShip++;
                    break;
                case "2":
                    friendShip = 0;
                    break;
            }
        }
        //

        return ans;
    }

}
