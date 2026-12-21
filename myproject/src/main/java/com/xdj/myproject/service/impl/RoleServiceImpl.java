package com.xdj.myproject.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.xdj.myproject.bean.SysRole;
import com.xdj.myproject.bean.SysRoleMenu;
import com.xdj.myproject.mapper.SysRoleMapper;
import com.xdj.myproject.mapper.SysRoleMenuMapper;
import com.xdj.myproject.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

@Service
public class RoleServiceImpl implements RoleService {

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private SysRoleMenuMapper sysRoleMenuMapper;

    @Autowired
    @Qualifier("queryUserExecutor")
    private Executor queryUserExecutor;

    @Override
    @Async("queryUserExecutor")
    public List<SysRole> listRoles() {
        // 交给 Spring 线程池异步执行角色查询
        return CompletableFuture.supplyAsync(
                () -> sysRoleMapper.selectList(new QueryWrapper<SysRole>().orderByAsc("id")),
                queryUserExecutor).join();
    }

    @Override
    public boolean addRole(SysRole role) {
        return sysRoleMapper.insert(role) > 0;
    }

    @Override
    public boolean updateRole(SysRole role) {
        return sysRoleMapper.updateById(role) > 0;
    }

    @Override
    @Transactional
    public boolean deleteRole(Integer id) {
        sysRoleMapper.deleteById(id);
        sysRoleMenuMapper.delete(new QueryWrapper<SysRoleMenu>().eq("role_id", id));
        return true;
    }

    @Override
    public List<Integer> listMenuIds(Integer roleId) {
        List<SysRoleMenu> list = sysRoleMenuMapper.selectList(
                new QueryWrapper<SysRoleMenu>().eq("role_id", roleId));
        return list.stream().map(SysRoleMenu::getMenuId).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void assignMenus(Integer roleId, List<Integer> menuIds) {
        sysRoleMenuMapper.delete(new QueryWrapper<SysRoleMenu>().eq("role_id", roleId));
        if (menuIds == null || menuIds.isEmpty()) {
            return;
        }
        for (Integer menuId : new ArrayList<>(menuIds)) {
            if (menuId == null) {
                continue;
            }
            SysRoleMenu roleMenu = new SysRoleMenu();
            roleMenu.setRoleId(roleId);
            roleMenu.setMenuId(menuId);
            sysRoleMenuMapper.insert(roleMenu);
        }
    }
}
