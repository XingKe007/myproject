package com.xdj.myproject.utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色编码工具
 */
public final class RoleUtil {

    private RoleUtil() {
    }

    /**
     * 将 xdj_user.role 中逗号分隔的角色编码拆分为集合
     */
    public static List<String> split(String roles) {
        if (roles == null || roles.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return Arrays.stream(roles.split(","))
                .map(String::trim)
                .filter(code -> !code.isEmpty())
                .collect(Collectors.toList());
    }
}
