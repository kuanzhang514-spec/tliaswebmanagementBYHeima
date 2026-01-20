/*
package com.example.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;

import java.io.IOException;

@WebFilter(urlPatterns = "/*")
public class DoFilter implements Filter {  //实现package jakarta.servlet;这个包下的
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        System.out.println("Filter创建方法....");

    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        System.out.println("拦截到了方法....");
        filterChain.doFilter(servletRequest, servletResponse);  //放行，第三个参数调用方法，形参是前两个参数
    }

    @Override
    public void destroy() {
        System.out.println("Filter销毁方法....");

    }
}
*/
