package com.xdj.myproject.bean;

import lombok.Data;

@Data
public class XdjUserVo extends  XdjUser{
    private  int pageSize;
    private  int pageNum;
}
