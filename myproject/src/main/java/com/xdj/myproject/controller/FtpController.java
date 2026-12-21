package com.xdj.myproject.controller;

import com.alibaba.fastjson.JSONObject;
import com.xdj.myproject.utils.FTPUtil;
import org.apache.commons.io.FileUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@RestController
public class FtpController {

    @RequestMapping("ftpUpload")
    public JSONObject FtpUpload(HttpServletRequest request) throws IOException {
        MultipartHttpServletRequest servletRequest = (MultipartHttpServletRequest) request;
        MultipartFile mfile = servletRequest.getFile("file");
        String filename = mfile.getName();
        File file = new File(filename);
        FileUtils.copyInputStreamToFile(mfile.getInputStream(), file);
        List<File> fileList = new ArrayList<>();
        fileList.add(file);
        String remotePath = "C:\\Users\\mi\\java_file_test";
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("path", remotePath);
        jsonObject.put("fielName", filename);
        FTPUtil ftpUtil = new FTPUtil();
        if (ftpUtil.uploadFile(remotePath, fileList)) {

            jsonObject.put("msg", "上传成功！");
            return jsonObject;
        }
        jsonObject.put("msg", "上传失败！");
        return jsonObject;

    }

}
