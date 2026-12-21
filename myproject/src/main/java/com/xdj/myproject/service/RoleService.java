package com.xdj.myproject.service;

import com.xdj.myproject.bean.SysRole;

import java.util.List;

public interface RoleService {

    List<SysRole> listRoles();

    boolean addRole(SysRole role);

    boolean updateRole(SysRole role);

    boolean deleteRole(Integer id);

    List<Integer> listMenuIds(Integer roleId);

    void assignMenus(Integer roleId, List<Integer> menuIds);
}
