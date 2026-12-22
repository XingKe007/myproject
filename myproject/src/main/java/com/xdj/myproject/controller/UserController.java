package com.xdj.myproject.controller;

import com.github.pagehelper.PageInfo;
import com.xdj.myproject.annotation.SystemLog;
import com.xdj.myproject.bean.XdjUser;
import com.xdj.myproject.bean.XdjUserVo;
import com.xdj.myproject.service.UserService;
import io.swagger.annotations.Api;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

import java.util.*;

import static com.sun.corba.se.impl.util.RepositoryId.cache;

@Api
@RestController
public class UserController implements Cloneable {


    MultiValueMap<String, String> result = (MultiValueMap)cache.get(MultiValueMap.class.getClassLoader());

    @Autowired
    @Qualifier(value ="userImpl")
    UserService userService;

    @Autowired
    @Qualifier(value ="userImpl_plus")
    UserService userService_plus;

    @RequiresPermissions("system:user:list")
    @RequestMapping("queryUser")
    @ResponseBody
    @SystemLog(module = "用户管理", value = "查询用户列表")
    public PageInfo<XdjUser>  queryUserById(@RequestBody XdjUserVo userVo) {
        return userService.queryUser(userVo);
    }

    @RequiresPermissions("system:user:list")
    @RequestMapping("queryUserplus")
    @ResponseBody
    @SystemLog(module = "用户管理", value = "查询用户列表(增强)")
    public PageInfo<XdjUser>  queryUserplus(@RequestBody XdjUserVo userVo) {
        return userService_plus.queryUser(userVo);
    }


    public static void main(String[] args) {
        double random = Math.random();
        System.out.println(random);
        Scanner in = new Scanner(System.in);
        ArrayList<Integer> ay = new ArrayList<>();

        while (in.hasNextInt()) {
            int a = in.nextInt();
            int b;
            if (a >= 100 && a < 0) {
                continue;
            } else {
                if (a == 0) {
                    System.out.println("程序结束");
                    break;
                }
                b = (int) Math.floor(a / 3);
                if (a % 3 == 2) {
                    b += 1;
                }
                System.out.println(b);
            }
        }

    }

}
