package com.xdj.myproject.controller;

import com.xdj.myproject.bean.ResponseBean;
import com.xdj.myproject.bean.SysRole;
import com.xdj.myproject.service.RoleService;
import io.swagger.annotations.Api;
import org.apache.shiro.authz.annotation.RequiresRoles;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 角色管理，仅 admin 角色可访问
 */
@Api(tags = "角色管理")
@RestController
@RequestMapping("/role")
@RequiresRoles("admin")
public class RoleController {

    @Autowired
    private RoleService roleService;

    @GetMapping("/list")
    public ResponseBean list() {
        return new ResponseBean(200, "查询成功", roleService.listRoles());
    }

    @PostMapping("/save")
    public ResponseBean save(@RequestBody SysRole role) {
        boolean success = roleService.addRole(role);
        return new ResponseBean(success ? 200 : 500, success ? "新增成功" : "新增失败", role);
    }

    @PutMapping("/update")
    public ResponseBean update(@RequestBody SysRole role) {
        boolean success = roleService.updateRole(role);
        return new ResponseBean(success ? 200 : 500, success ? "修改成功" : "修改失败", role);
    }

    @DeleteMapping("/{id}")
    public ResponseBean delete(@PathVariable Integer id) {
        boolean success = roleService.deleteRole(id);
        return new ResponseBean(success ? 200 : 500, success ? "删除成功" : "删除失败", null);
    }

    /**
     * 查询角色已授权的菜单ID
     */
    @GetMapping("/{id}/menuIds")
    public ResponseBean menuIds(@PathVariable Integer id) {
        return new ResponseBean(200, "查询成功", roleService.listMenuIds(id));
    }

    /**
     * 为角色分配菜单
     */
    @PutMapping("/{id}/menus")
    public ResponseBean assignMenus(@PathVariable Integer id, @RequestBody List<Integer> menuIds) {
        roleService.assignMenus(id, menuIds);
        return new ResponseBean(200, "授权成功", null);
    }
}
