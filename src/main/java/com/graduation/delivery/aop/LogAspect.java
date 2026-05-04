package com.graduation.delivery.aop;

import com.graduation.delivery.common.JwtUtils;
import com.graduation.delivery.common.annotation.LogOperation;
import com.graduation.delivery.entity.SysOperationLog;
import com.graduation.delivery.service.SysOperationLogService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.Date;

@Aspect
@Component
public class LogAspect {

    @Autowired
    private SysOperationLogService sysOperationLogService;

    @Around("@annotation(com.graduation.delivery.common.annotation.LogOperation)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long beginTime = System.currentTimeMillis();
        
        // 执行方法
        Object result = point.proceed();
        
        // 执行时长(毫秒)
        long time = System.currentTimeMillis() - beginTime;

        // 异步保存日志
        saveLog(point, (int) time);

        return result;
    }

    private void saveLog(ProceedingJoinPoint joinPoint, int time) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        SysOperationLog sysLog = new SysOperationLog();
        LogOperation logOperation = method.getAnnotation(LogOperation.class);
        if (logOperation != null) {
            // 注解上的描述
            sysLog.setModule(logOperation.module());
            sysLog.setAction(logOperation.action());
        }

        // 获取request
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            // 设置IP地址
            sysLog.setIpAddress(getIpAddr(request));
            // 提取操作人身份
            sysLog.setOperator(resolveOperator(request));
        } else {
            sysLog.setIpAddress("unknown");
            sysLog.setOperator("system");
        }

        sysLog.setCostTime(time);
        sysLog.setCreateTime(new Date());

        // 使用异步或者线程池来保存，这里为了简单直接调用Service（SpringBoot也可以用@Async标注）
        sysOperationLogService.save(sysLog);
    }
    
    /**
     * 从头部Token提取用户名/Role作为操作人
     */
    private String resolveOperator(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (StringUtils.hasText(token) && token.startsWith("Bearer ")) {
                token = token.substring(7);
                String role = JwtUtils.getRole(token);
                // JWTUtils 里可能没有存放单独的username，可以存 userId 代替或者如果有getUsername方法就调用
                Long userId = JwtUtils.getUserId(token);
                return role + "-" + userId;
            }
        } catch (Exception e) {
            // 解析异常时不阻塞业务，兜底处理
        }
        return "unknown";
    }

    /**
     * 获取请求客户端端IP
     */
    private String getIpAddr(HttpServletRequest request) {
        String ip = request.getHeader("x-forwarded-for");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
