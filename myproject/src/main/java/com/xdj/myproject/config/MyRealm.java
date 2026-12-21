package com.xdj.myproject.config;

import com.xdj.myproject.bean.SysMenu;
import com.xdj.myproject.bean.XdjUser;
import com.xdj.myproject.service.MenuService;
import com.xdj.myproject.service.UserService;
import com.xdj.myproject.utils.JwtUtil;
import com.xdj.myproject.utils.RoleUtil;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authc.AuthenticationInfo;
import org.apache.shiro.authc.AuthenticationToken;
import org.apache.shiro.authc.SimpleAuthenticationInfo;
import org.apache.shiro.authc.UnknownAccountException;
import org.apache.shiro.authz.AuthorizationInfo;
import org.apache.shiro.authz.SimpleAuthorizationInfo;
import org.apache.shiro.realm.AuthorizingRealm;
import org.apache.shiro.subject.PrincipalCollection;

import java.util.List;

/**
 * Shiro Realm：基于 JWT 完成认证，基于数据库中的角色/菜单完成授权
 */
public class MyRealm extends AuthorizingRealm {

    private final UserService userService;

    private final MenuService menuService;

    public MyRealm(UserService userService, MenuService menuService) {
        this.userService = userService;
        this.menuService = menuService;
    }

    @Override
    public boolean supports(AuthenticationToken token) {
        return token instanceof JwtToken;
    }

    /**
     * 认证：token 的签名与有效期已在 JwtFilter 中校验，这里只负责确认用户是否存在
     */
    @Override
    protected AuthenticationInfo doGetAuthenticationInfo(AuthenticationToken authcToken) {
        Object principal = authcToken.getPrincipal();
        if (principal == null || StringUtils.isBlank(principal.toString())) {
            throw new AuthenticationException("JWT token 不能为空");
        }
        String token = principal.toString();
        String username = JwtUtil.getUsername(token);
        if (StringUtils.isBlank(username)) {
            throw new AuthenticationException("JWT token 解析失败");
        }
        XdjUser query = new XdjUser();
        query.setName(username);
        XdjUser user = userService.queryUserByItems(query);
        if (user == null) {
            throw new UnknownAccountException("用户不存在：" + username);
        }
        return new SimpleAuthenticationInfo(token, token, getName());
    }

    /**
     * 授权：查询用户角色及其角色拥有的菜单权限
     */
    @Override
    protected AuthorizationInfo doGetAuthorizationInfo(PrincipalCollection principalCollection) {
        Object principal = principalCollection.getPrimaryPrincipal();
        SimpleAuthorizationInfo info = new SimpleAuthorizationInfo();
        if (principal == null) {
            return info;
        }
        String username = JwtUtil.getUsername(principal.toString());
        if (StringUtils.isBlank(username)) {
            return info;
        }
        XdjUser query = new XdjUser();
        query.setName(username);
        XdjUser user = userService.queryUserByItems(query);
        if (user == null) {
            return info;
        }
        List<String> roles = RoleUtil.split(user.getRole());
        info.addRoles(roles);
        List<SysMenu> menus = menuService.listMenusByRoles(roles);
        for (SysMenu menu : menus) {
            if (StringUtils.isNotBlank(menu.getPerms())) {
                info.addStringPermission(menu.getPerms());
            }
        }
        return info;
    }
}
