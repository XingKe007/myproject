package com.xdj.myproject.bean;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName(value = "xdj_user")
public class XdjUser implements Cloneable{

    private  int id;
    private  String name;
    private  int age;
    private  String address;
    private  String pwd;
    private  String salt;
    private  String role;



    @Override
    public XdjUser clone() throws CloneNotSupportedException {
        // TODO Auto-generated method stub
        return (XdjUser) super.clone();
    }


}
