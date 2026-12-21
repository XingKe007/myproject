package com.xdj.myproject.Filter;

import com.auth0.jwt.exceptions.SignatureVerificationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.xdj.myproject.bean.ResponseBean;
import com.xdj.myproject.config.JwtToken;
import com.xdj.myproject.utils.JsonConvertUtil;
import com.xdj.myproject.utils.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.shiro.authc.AuthenticationToken;
import org.apache.shiro.subject.Subject;
import org.apache.shiro.web.filter.authc.BasicHttpAuthenticationFilter;
import org.apache.shiro.web.util.WebUtils;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestMethod;

import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * JWT 鉴权过滤器：校验请求头 Authorization 中的 token
 */
@Slf4j
public class JwtFilter extends BasicHttpAuthenticationFilter {

    private static final String HEADER = "Authorization";

    private static final String ERROR_ATTR = "jwtAuthError";

    /**
     * 支持跨域
     */
    @Override
    protected boolean preHandle(ServletRequest request, ServletResponse response) throws Exception {
        HttpServletRequest httpServletRequest = (HttpServletRequest) request;
        HttpServletResponse httpServletResponse = (HttpServletResponse) response;
        httpServletResponse.setHeader("Access-control-Allow-Origin", "*");
        httpServletResponse.setHeader("Access-Control-Allow-Methods", "GET,POST,OPTIONS,PUT,DELETE");
        httpServletResponse.setHeader("Access-Control-Allow-Headers", "Authorization,Origin,X-Requested-With,Content-Type,Accept");

        // 跨域时会首先发送一个option请求，这里我们给option请求直接返回正常状态
        if (httpServletRequest.getMethod().equals(RequestMethod.OPTIONS.name())) {
            httpServletResponse.setStatus(HttpStatus.OK.value());
            return false;
        }
        return super.preHandle(httpServletRequest, httpServletResponse);
    }

    /**
     * 判断请求是否允许访问
     */
    @Override
    protected boolean isAccessAllowed(ServletRequest request, ServletResponse response, Object mappedValue) {
        HttpServletRequest httpServletRequest = (HttpServletRequest) request;
        String token = httpServletRequest.getHeader(HEADER);
        if (StringUtils.isBlank(token)) {
            request.setAttribute(ERROR_ATTR, "请先登录");
            return false;
        }
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        try {
            //校验签名与有效期
            JwtUtil.verify(token);
            //触发 MyRealm 认证
            Subject subject = getSubject(request, response);
            subject.login(new JwtToken(token));
            return true;
        } catch (TokenExpiredException e) {
            request.setAttribute(ERROR_ATTR, "token已过期，请重新登录");
        } catch (SignatureVerificationException e) {
            request.setAttribute(ERROR_ATTR, "token签名校验失败");
        } catch (Exception e) {
            log.warn("JWT 认证失败: {}", e.getMessage());
            request.setAttribute(ERROR_ATTR, "token无效");
        }
        return false;
    }

    /**
     * 拒绝访问时返回 JSON
     */
    @Override
    protected boolean onAccessDenied(ServletRequest request, ServletResponse response) {
        Object msg = request.getAttribute(ERROR_ATTR);
        response401(response, msg == null ? "请先登录" : msg.toString());
        return false;
    }

    @Override
    protected AuthenticationToken createToken(ServletRequest servletRequest, ServletResponse servletResponse) {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        return new JwtToken(request.getHeader(HEADER));
    }

    /**
     * 无需转发，直接返回Response信息
     */
    private void response401(ServletResponse response, String msg) {
        HttpServletResponse httpServletResponse = WebUtils.toHttp(response);
        httpServletResponse.setStatus(HttpStatus.UNAUTHORIZED.value());
        httpServletResponse.setCharacterEncoding("UTF-8");
        httpServletResponse.setContentType("application/json; charset=utf-8");
        try (PrintWriter out = httpServletResponse.getWriter()) {
            String data = JsonConvertUtil.objectToJson(
                    new ResponseBean(HttpStatus.UNAUTHORIZED.value(), "无权访问(Unauthorized):" + msg, null));
            out.append(data);
        } catch (IOException e) {
            log.error("返回401信息失败", e);
        }
    }
}
