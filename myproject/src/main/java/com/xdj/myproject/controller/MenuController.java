package com.xdj.myproject.controller;

import com.xdj.myproject.bean.ResponseBean;
import com.xdj.myproject.bean.SysMenu;
import com.xdj.myproject.bean.XdjUser;
import com.xdj.myproject.service.MenuService;
import com.xdj.myproject.service.UserService;
import com.xdj.myproject.utils.JwtUtil;
import com.xdj.myproject.utils.RoleUtil;
import io.swagger.annotations.Api;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authz.annotation.RequiresRoles;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜单管理
 */
@Api(tags = "菜单管理")
@RestController
@RequestMapping("/menu")
public class MenuController {

    @Autowired
    private MenuService menuService;

    @Autowired
    @Qualifier(value = "userImpl")
    private UserService userService;

    /**
     * 当前登录用户可见的菜单（树形）
     */
    @GetMapping("/my")
    public ResponseBean myMenus() {
        return new ResponseBean(200, "查询成功", menuService.treeMenusByRoles(currentRoles()));
    }

    @GetMapping("/list")
    @RequiresRoles("admin")
    public ResponseBean list() {
        return new ResponseBean(200, "查询成功", menuService.listMenus());
    }

    @GetMapping("/tree")
    @RequiresRoles("admin")
    public ResponseBean tree() {
        return new ResponseBean(200, "查询成功", menuService.treeMenus());
    }

    @PostMapping("/save")
    @RequiresRoles("admin")
    public ResponseBean save(@RequestBody SysMenu menu) {
        boolean success = menuService.addMenu(menu);
        return new ResponseBean(success ? 200 : 500, success ? "新增成功" : "新增失败", menu);
    }

    @PutMapping("/update")
    @RequiresRoles("admin")
    public ResponseBean update(@RequestBody SysMenu menu) {
        boolean success = menuService.updateMenu(menu);
        return new ResponseBean(success ? 200 : 500, success ? "修改成功" : "修改失败", menu);
    }

    @DeleteMapping("/{id}")
    @RequiresRoles("admin")
    public ResponseBean delete(@PathVariable Integer id) {
        boolean success = menuService.deleteMenu(id);
        return new ResponseBean(success ? 200 : 500, success ? "删除成功" : "删除失败", null);
    }

    /**
     * 从当前 token 解析用户名并查询数据库中的角色，保证角色变更后立即生效
     */
    private List<String> currentRoles() {
        Object principal = SecurityUtils.getSubject().getPrincipal();
        if (principal == null) {
            return new ArrayList<>();
        }
        String username = JwtUtil.getUsername(principal.toString());
        if (StringUtils.isBlank(username)) {
            return new ArrayList<>();
        }
        XdjUser query = new XdjUser();
        query.setName(username);
        XdjUser user = userService.queryUserByItems(query);
        return user == null ? new ArrayList<>() : RoleUtil.split(user.getRole());
    }
}
