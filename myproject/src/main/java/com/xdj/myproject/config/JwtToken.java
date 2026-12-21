package com.xdj.myproject.config;

import com.xdj.myproject.utils.JwtUtil;
import org.apache.shiro.authc.AuthenticationToken;

/**
 * @program:
 * @description:
 * @author: sun jingchun
 * @create: 2021-10-26 17:44
 **/
public class JwtToken  implements AuthenticationToken {

    private String token;

    //构造方法
    public JwtToken(String token) {
        this.token = token;
    }

    @Override
    public Object getPrincipal() {
        return token;
    }

    @Override
    public Object getCredentials() {
        return JwtUtil.getClaim(token,"password");
    }

    public String getPwd() {
        return JwtUtil.getClaim(token,"password");
    }
    public String getUsername() {
        return JwtUtil.getClaim(token,"username");
    }
}
