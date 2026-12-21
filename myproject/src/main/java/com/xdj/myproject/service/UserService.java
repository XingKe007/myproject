package com.xdj.myproject.service;

import com.github.pagehelper.PageInfo;
import com.xdj.myproject.bean.XdjUser;
import com.xdj.myproject.bean.XdjUserVo;

public interface UserService {
    PageInfo<XdjUser>  queryUser(XdjUserVo userVo);
    XdjUser queryUserByItems(XdjUser userBean);
}
