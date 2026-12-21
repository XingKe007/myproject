package com.xdj.myproject.service;

import com.xdj.myproject.bean.SysMenu;

import java.util.List;

public interface MenuService {

    /**
     * 查询全部菜单
     */
    List<SysMenu> listMenus();

    /**
     * 查询全部菜单（树形）
     */
    List<SysMenu> treeMenus();

    /**
     * 根据角色编码查询菜单
     */
    List<SysMenu> listMenusByRoles(List<String> roleCodes);

    /**
     * 根据角色编码查询菜单（树形）
     */
    List<SysMenu> treeMenusByRoles(List<String> roleCodes);

    boolean addMenu(SysMenu menu);

    boolean updateMenu(SysMenu menu);

    boolean deleteMenu(Integer id);
}
