package com.xdj.myproject.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜单/权限表
 */
@Data
@TableName("sys_menu")
public class SysMenu {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 父级菜单ID，0 表示顶级
     */
    @TableField("parent_id")
    private Integer parentId;

    /**
     * 菜单名称
     */
    @TableField("menu_name")
    private String menuName;

    /**
     * 路由地址
     */
    @TableField("path")
    private String path;

    /**
     * 前端组件
     */
    @TableField("component")
    private String component;

    /**
     * 权限标识，如 system:role:list
     */
    @TableField("perms")
    private String perms;

    /**
     * 图标
     */
    @TableField("icon")
    private String icon;

    /**
     * 类型：M 目录、C 菜单、F 按钮
     */
    @TableField("menu_type")
    private String menuType;

    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;

    /**
     * 是否显示：1 显示，0 隐藏
     */
    @TableField("visible")
    private Integer visible;

    /**
     * 子菜单，仅用于返回树形结构
     */
    @TableField(exist = false)
    private List<SysMenu> children = new ArrayList<>();
}
