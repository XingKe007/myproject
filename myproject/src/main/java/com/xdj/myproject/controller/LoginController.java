package com.xdj.myproject.controller;

import com.xdj.myproject.annotation.SystemLog;
import com.xdj.myproject.bean.LoginVo;
import com.xdj.myproject.bean.ResponseBean;
import com.xdj.myproject.bean.SysMenu;
import com.xdj.myproject.bean.XdjUser;
import com.xdj.myproject.service.MenuService;
import com.xdj.myproject.service.UserService;
import com.xdj.myproject.utils.JwtUtil;
import com.xdj.myproject.utils.RoleUtil;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.crypto.hash.SimpleHash;
import org.apache.shiro.util.ByteSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 登录认证
 */
@Api(tags = "登录认证")
@RestController
@Slf4j
public class LoginController {

    /**
     * 默认盐值（当用户表 salt 为空时使用）
     */
    private static final String DEFAULT_SALT = "admin";

    /**
     * 密码摘要迭代次数
     */
    private static final int HASH_ITERATIONS = 100;

    @Autowired
    @Qualifier(value = "userImpl")
    private UserService userService;

    @Autowired
    private MenuService menuService;

    /**
     * 登录：校验用户名密码，成功后返回 JWT 以及该用户可见的角色与菜单
     */
    @PostMapping("/login")
    @SystemLog(module = "登录认证", value = "用户登录", saveResult = false)
    public ResponseBean login(@RequestBody LoginVo loginVo) {
        if (loginVo == null || StringUtils.isBlank(loginVo.getUsername())) {
            return new ResponseBean(400, "用户名不能为空", null);
        }
        if (StringUtils.isBlank(loginVo.getPwd())) {
            return new ResponseBean(400, "密码不能为空", null);
        }

        XdjUser query = new XdjUser();
        query.setName(loginVo.getUsername());
        XdjUser user = userService.queryUserByItems(query);
        if (user == null || !passwordMatches(loginVo.getPwd(), user)) {
            return new ResponseBean(401, "用户名或密码错误", null);
        }

        List<String> roles = RoleUtil.split(user.getRole());
        String token = JwtUtil.createToken(user.getId(), user.getName(), roles);
        List<SysMenu> menus = menuService.treeMenusByRoles(roles);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("token", token);
        data.put("userId", user.getId());
        data.put("username", user.getName());
        data.put("roles", roles);
        data.put("menus", menus);
        log.info("用户 {} 登录成功，角色：{}", user.getName(), roles);
        return new ResponseBean(200, "登录成功", data);
    }

    /**
     * 校验密码：MD5 + 盐 + 100 次迭代，与 Shiro SimpleHash 规则一致
     */
    private boolean passwordMatches(String rawPwd, XdjUser user) {
        if (StringUtils.isBlank(user.getPwd())) {
            return false;
        }
        String salt = StringUtils.isBlank(user.getSalt()) ? DEFAULT_SALT : user.getSalt();
        String encryptPwd = new SimpleHash("MD5", rawPwd, ByteSource.Util.bytes(salt), HASH_ITERATIONS).toString();
        return encryptPwd.equalsIgnoreCase(user.getPwd());
    }
}
