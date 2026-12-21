package com.xdj.myproject.Filter;

import com.xdj.myproject.bean.XdjUser;
import com.xdj.myproject.config.JwtToken;
import com.xdj.myproject.utils.JwtUtil;
import com.xdj.myproject.utils.RoleUtil;
import com.xdj.myproject.service.UserService;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.AuthenticationToken;
import org.apache.shiro.web.filter.authc.BasicHttpAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestMethod;

import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;


public class JwtLoginFilter extends BasicHttpAuthenticationFilter {

            @Value("${jwt.anonymous.urls}")
            private String anonymousStr;

            @Autowired
            RedisTemplate redisTemplate;
            @Autowired
            @Qualifier(value ="userImpl")
            private UserService userService;


            @Override
            protected boolean onAccessDenied(ServletRequest servletRequest, ServletResponse servletResponse) throws Exception {
                return true;
            }


            /**
             * 此处为AccessToken刷新，进行判断RefreshToken是否过期，未过期就返回新的AccessToken且继续正常访问
             *
             * @param servletRequest
             * @param servletResponse
             * @return
             */
            private boolean refreshToken(ServletRequest servletRequest, ServletResponse servletResponse)throws Exception {
                HttpServletRequest request = (HttpServletRequest) servletRequest;
                HttpServletResponse response = (HttpServletResponse) servletResponse;
                //获取header，tokenStr
                String oldToken = request.getHeader("Authorization");
                String userName = JwtUtil.getUsername(oldToken);
                String key =  userName;
                //获取redis tokenStr
                String redisUserInfo = (String) redisTemplate.opsForValue().get(key);
                if (redisUserInfo != null) {
                    if (oldToken.equals(redisUserInfo)) {
                        XdjUser ub = new XdjUser();
                        ub.setName(userName);
                        XdjUser vo = userService.queryUserByItems(ub);
                        //重写生成token(刷新)
                        String newTokenStr = JwtUtil.createToken(vo.getId(), vo.getName(), RoleUtil.split(vo.getRole()));
                        JwtToken jwtToken = new JwtToken(newTokenStr);
//                        userService.addTokenToRedis(userName, newTokenStr);
                        SecurityUtils.getSubject().login(jwtToken);
                        response.setHeader("Authorization", newTokenStr);
                        return true;
                    }
                }
                return false;
            }


            /**
             * token有问题
             *
             * @param response
             * @param code
             * @param msg
             */
            private void handler401(ServletResponse response, int code, String msg) {
                try {
                    HttpServletResponse httpResponse = (HttpServletResponse) response;
                    httpResponse.setStatus(HttpStatus.OK.value());
                    response.setContentType("application/json;charset=utf-8");
                    httpResponse.getWriter().write("{\"code\":" + code + ", \"msg\":\"" + msg + "\"}");
                } catch (IOException e) {
                    System.out.println(e.getMessage());
                }
            }



            /**
             * 支持跨域
             *
             * @param request
             * @param response
             * @return
             * @throws Exception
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


            @Override
            protected AuthenticationToken createToken(ServletRequest servletRequest, ServletResponse servletResponse) {
                HttpServletRequest request = (HttpServletRequest) servletRequest;
                String token = request.getHeader("Authorization");
                return new JwtToken(token);
            }
        }