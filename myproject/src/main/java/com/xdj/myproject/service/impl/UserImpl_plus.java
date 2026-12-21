package com.xdj.myproject.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.xdj.myproject.bean.XdjUser;
import com.xdj.myproject.bean.XdjUserVo;
import com.xdj.myproject.mapper.UserMapper_plus;
import com.xdj.myproject.service.UserService;
import org.apache.shiro.util.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;


@Service
public class UserImpl_plus implements UserService {

    @Autowired
    UserMapper_plus userMapper_plus;

    @Autowired
    @Qualifier("queryUserExecutor")
    private Executor queryUserExecutor;

    @Override
    public PageInfo<XdjUser> queryUser(XdjUserVo userVo) {
        // 三个查询互不依赖，交给 Spring 线程池并发执行
        CompletableFuture<PageInfo> selectListFuture = CompletableFuture.supplyAsync(() -> {

//            PageHelper.startPage(userVo.getPageNum(), userVo.getPageSize());
//            //startPage后紧跟的这个查询就是分页查询
//            System.out.println("------------------selectList-----------------------------");
//            List<XdjUser> userBeanList = userMapper_plus.selectList(null);
//            PageInfo pageInfo = new PageInfo<>(userBeanList);
//            userBeanList.stream().forEach(System.out::println);
//            System.out.println(pageInfo);


            // PageHelper 基于 ThreadLocal，startPage 必须在同一个线程内紧跟查询
            PageHelper.startPage(userVo.getPageNum(), userVo.getPageSize());
            //startPage后紧跟的这个查询就是分页查询
            System.out.println("------------------selectList-----------------------------");
            List<XdjUser> userBeanList = userMapper_plus.selectList(null);
            PageInfo pageInfo = new PageInfo<>(userBeanList);
            userBeanList.stream().forEach(System.out::println);
            System.out.println(pageInfo);
            return pageInfo;
        }, queryUserExecutor);

        CompletableFuture<Void> selectObjsFuture = CompletableFuture.runAsync(() -> {
            System.out.println("------------------selectObjs-----------------------------");
            QueryWrapper<XdjUser> queryWrapper = new QueryWrapper<>();
            queryWrapper.ge("age", 22);
            List<Object> list = userMapper_plus.selectObjs(queryWrapper);
            list.forEach(System.out::println);
        }, queryUserExecutor);

        CompletableFuture<Void> selectPageFuture = CompletableFuture.runAsync(() -> {
            System.out.println("--------------------selectPage---------------------------");
            Page<XdjUser> page = new Page<>(userVo.getPageNum(), userVo.getPageSize());
            IPage<XdjUser> userIPage = userMapper_plus.selectPage(page, null);
            System.out.println("总记录数:" + userIPage.getTotal());
            System.out.println("总页数:" + userIPage.getPages());
            List<XdjUser> userList = userIPage.getRecords();
            userList.forEach(System.out::println);
        }, queryUserExecutor);

        // 等待全部查询完成
        CompletableFuture.allOf(selectListFuture, selectObjsFuture, selectPageFuture).join();

        return selectListFuture.join();
    }

    @Override
    public XdjUser queryUserByItems(XdjUser userBean) {
        List<XdjUser> stringList = userMapper_plus.selectBatchIds(null);
        if (CollectionUtils.isEmpty(stringList)) {
            return null;
        }
        return stringList.get(0);
    }
}

