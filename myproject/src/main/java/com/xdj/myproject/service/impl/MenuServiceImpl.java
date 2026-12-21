package com.xdj.myproject.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.xdj.myproject.bean.SysMenu;
import com.xdj.myproject.bean.SysRoleMenu;
import com.xdj.myproject.mapper.SysMenuMapper;
import com.xdj.myproject.mapper.SysRoleMenuMapper;
import com.xdj.myproject.service.MenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class MenuServiceImpl implements MenuService {

    /**
     * 超级管理员角色编码，拥有全部菜单
     */
    public static final String ADMIN_ROLE = "admin";

    @Autowired
    private SysMenuMapper sysMenuMapper;

    @Autowired
    private SysRoleMenuMapper sysRoleMenuMapper;

    @Override
    public List<SysMenu> listMenus() {
        return sysMenuMapper.selectList(new QueryWrapper<SysMenu>()
                .orderByAsc("sort")
                .orderByAsc("id"));
    }

    @Override
    public List<SysMenu> treeMenus() {
        return buildTree(listMenus());
    }

    @Override
    public List<SysMenu> listMenusByRoles(List<String> roleCodes) {
        if (roleCodes == null || roleCodes.isEmpty()) {
            return new ArrayList<>();
        }
        if (roleCodes.contains(ADMIN_ROLE)) {
            return listMenus();
        }
        return sysMenuMapper.selectByRoleCodes(roleCodes);
    }

    @Override
    public List<SysMenu> treeMenusByRoles(List<String> roleCodes) {
        return buildTree(listMenusByRoles(roleCodes));
    }

    @Override
    public boolean addMenu(SysMenu menu) {
        return sysMenuMapper.insert(menu) > 0;
    }

    @Override
    public boolean updateMenu(SysMenu menu) {
        return sysMenuMapper.updateById(menu) > 0;
    }

    @Override
    @Transactional
    public boolean deleteMenu(Integer id) {
        sysMenuMapper.deleteById(id);
        //删除子菜单
        sysMenuMapper.delete(new QueryWrapper<SysMenu>().eq("parent_id", id));
        //删除角色与菜单的关联
        sysRoleMenuMapper.delete(new QueryWrapper<SysRoleMenu>().eq("menu_id", id));
        return true;
    }

    /**
     * 将平铺菜单组装成树
     */
    private List<SysMenu> buildTree(List<SysMenu> menus) {
        if (menus == null || menus.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Integer, SysMenu> menuMap = new LinkedHashMap<>();
        for (SysMenu menu : menus) {
            menu.setChildren(new ArrayList<>());
            menuMap.put(menu.getId(), menu);
        }
        List<SysMenu> roots = new ArrayList<>();
        for (SysMenu menu : menus) {
            Integer parentId = menu.getParentId();
            if (parentId == null || parentId == 0 || !menuMap.containsKey(parentId)) {
                roots.add(menu);
            } else {
                menuMap.get(parentId).getChildren().add(menu);
            }
        }
        return Collections.unmodifiableList(roots);
    }
}
