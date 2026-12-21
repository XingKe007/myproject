package com.xdj.myproject.mapper;

import com.xdj.myproject.bean.XdjUser;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;


@Mapper
public interface UserMapper {
    List<XdjUser> queryUser();
    List<XdjUser> queryUserByItems(XdjUser userBean);
}
