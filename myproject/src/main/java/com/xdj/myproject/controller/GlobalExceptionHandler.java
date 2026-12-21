package com.xdj.myproject.controller;

import com.xdj.myproject.bean.ResponseBean;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authz.AuthorizationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理：将 Shiro 的认证/授权异常转换为 JSON 返回
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 无权限（角色或权限不足）
     */
    @ExceptionHandler(AuthorizationException.class)
    public ResponseBean handleAuthorizationException(AuthorizationException e) {
        log.warn("无权限访问: {}", e.getMessage());
        return new ResponseBean(403, "无权限访问", null);
    }

    /**
     * 认证失败
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseBean handleAuthenticationException(AuthenticationException e) {
        log.warn("认证失败: {}", e.getMessage());
        return new ResponseBean(401, "认证失败:" + e.getMessage(), null);
    }
}
