package com.xdj.myproject.mapper;

import com.xdj.myproject.bean.XdjUser;

import java.util.List;


public interface UserMapper {
    List<XdjUser> queryUser();
    List<XdjUser> queryUserByItems(XdjUser userBean);
}
