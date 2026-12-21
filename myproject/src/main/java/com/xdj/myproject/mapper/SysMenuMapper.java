package com.xdj.myproject.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xdj.myproject.bean.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenu> {

    /**
     * 根据角色编码查询角色拥有的菜单
     */
    @Select("<script>" +
            "select distinct m.* from sys_menu m " +
            "inner join sys_role_menu rm on rm.menu_id = m.id " +
            "inner join sys_role r on r.id = rm.role_id " +
            "where r.role_code in " +
            "<foreach collection='roleCodes' item='code' open='(' separator=',' close=')'>#{code}</foreach> " +
            "order by m.sort asc, m.id asc" +
            "</script>")
    List<SysMenu> selectByRoleCodes(@Param("roleCodes") List<String> roleCodes);
}
