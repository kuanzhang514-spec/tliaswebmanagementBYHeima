package com.example.aop;

import com.example.annotation.LogOperation;
import com.example.mapper.OperateLogMapper;
import com.example.pojo.OperateLog;
import com.example.util.CurrentHolder;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.time.LocalDateTime;
import java.util.Arrays;

/*
 * AOP类，这个类用来实现把用户对后台表的增删改 操作 以日志的方式记录在数据库的表operate_log中
 *
 * */
@Aspect
@Component
public class OperationLogAspect {

    @Autowired
    private OperateLogMapper operateLogMapper;  //自动注入mapper接口的实现类

    // 环绕通知
    //Spring AOP 会根据 @Around 注解所在方法的形参类型，来决定这个切面应该匹配哪种注解。
    //LogOperation形参类型，那么就会匹配类名是LogOperation的注解
    @Around("@annotation(log)")
    public Object logUpdate(ProceedingJoinPoint joinPoint, LogOperation log) throws Throwable {
        // 记录开始时间
        long startTime = System.currentTimeMillis();
        // 执行方法
        Object result = joinPoint.proceed();  //执行被拦截的请求
        // 当前时间
        long endTime = System.currentTimeMillis();
        // 耗时
        long costTime = endTime - startTime;

        // 构建日志对象,把这个日志对象存在数据库表中
        OperateLog operateLog = new OperateLog();
        operateLog.setOperateEmpId(getCurrentUserId()); // 获取当前用户ID（从线程中获取的方法）
        operateLog.setOperateTime(LocalDateTime.now());
        operateLog.setClassName(joinPoint.getTarget().getClass().getName());
        operateLog.setMethodName(joinPoint.getSignature().getName());
        operateLog.setMethodParams(Arrays.toString(joinPoint.getArgs()));
        operateLog.setReturnValue(result.toString());
        operateLog.setCostTime(costTime);

        // 插入日志，调用mapper接口的方法，存入数据库中
        operateLogMapper.insert(operateLog);
        return result;
    }

    //获取当前用户ID
    private int getCurrentUserId() {
        return CurrentHolder.getCurrentId();  //调用线程的方法
    }
}
