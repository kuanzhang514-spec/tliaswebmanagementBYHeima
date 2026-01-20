package com.example.filter;

import com.example.util.CurrentHolder;
import com.example.util.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebFilter(urlPatterns = "/*")
public class TokenFilter implements Filter {
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        //1.获取到请求路径
        String requestURI = request.getRequestURI();

        //2.判断是否是登录请求，如果是，放行
        if (requestURI.contains("/login")) {
            filterChain.doFilter(request, response);
            return;
        }

        //3.获取请求头中的Token
        String token = request.getHeader("token");

        //4.判断token是否存在，如果不存在说明用户没有登陆，返回错误信息（401）
        if (token == null || token.isEmpty()) {
            System.out.println("token不存在，用户没有登陆");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        //5.如果存在token，校验令牌，如果令牌失效，返回错误信息（401）
        try {
            Claims claims = JwtUtils.parseJWT(token);  //解析token
            Integer empId = Integer.valueOf(claims.get("userId").toString());
            CurrentHolder.setCurrentId(empId); //调用静态方法，把当前操作的员工的id存储在这个线程的变量中
        } catch (Exception e) {
            System.out.println("token失效");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);  //401
            return;
        }

        //6.校验通过，放行
        filterChain.doFilter(request, response);

        //7. 清空当前线程绑定的id
        CurrentHolder.remove();
    }
}
