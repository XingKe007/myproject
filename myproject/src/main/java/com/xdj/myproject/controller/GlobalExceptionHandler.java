package com.xdj.myproject.controller;

import com.xdj.myproject.bean.ResponseBean;
import com.xdj.myproject.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authz.AuthorizationException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * 全局异常统一处理：所有 Controller 抛出的异常在此转换为统一的 ResponseBean，
 * 避免堆栈信息直接暴露给前端。与 {@code SystemLogAspect} 配合：
 * 切面负责记录日志，这里负责封装响应。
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

    /**
     * 业务异常（service/controller 主动抛出）
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseBean handleBusinessException(BusinessException e) {
        log.warn("业务异常: {}", e.getMessage());
        return new ResponseBean(e.getCode(), e.getMessage(), null);
    }

    /**
     * 请求参数校验失败（@RequestBody + @Valid）
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseBean handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> fieldError.getField() + ":" + fieldError.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b)
                .orElse("参数校验失败");
        log.warn("参数校验失败: {}", msg);
        return new ResponseBean(400, msg, null);
    }

    /**
     * 请求参数绑定失败（表单/查询参数）
     */
    @ExceptionHandler(BindException.class)
    public ResponseBean handleBindException(BindException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> fieldError.getField() + ":" + fieldError.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b)
                .orElse("参数绑定失败");
        log.warn("参数绑定失败: {}", msg);
        return new ResponseBean(400, msg, null);
    }

    /**
     * 请求体格式错误（JSON 解析失败）
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseBean handleHttpMessageNotReadableException(HttpMessageNotReadableException e) {
        log.warn("请求体格式错误: {}", e.getMessage());
        return new ResponseBean(400, "请求体格式错误", null);
    }

    /**
     * 参数类型不匹配（如字符串传给数字类型）
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseBean handleTypeMismatchException(MethodArgumentTypeMismatchException e) {
        log.warn("参数类型不匹配: {}", e.getMessage());
        return new ResponseBean(400, "参数类型不匹配: " + e.getName(), null);
    }

    /**
     * 兜底：未知系统异常
     */
    @ExceptionHandler(Exception.class)
    public ResponseBean handleException(Exception e) {
        log.error("系统异常", e);
        return new ResponseBean(500, "系统繁忙，请稍后重试", null);
    }
}
