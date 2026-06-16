package com.guofan.aspect;

import com.guofan.common.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;

@Aspect
@Component
@Slf4j
public class AccessLogAspect {

    // 切入点：拦截所有 module 下 controller 包里的方法
    @Pointcut("execution(* com.guofan.module..controller..*(..))")
    public void accessLog() {}

    @Around("accessLog()")
    public Object around(ProceedingJoinPoint pjp) throws Throwable {
        long start = System.currentTimeMillis();

        // 取请求信息（HTTP 方法 + URL）
        String httpMethod = "";
        String uri = "";
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest request = attrs.getRequest();
            httpMethod = request.getMethod();
            uri = request.getRequestURI();
        }

        // 目标方法名
        String method = pjp.getSignature().toShortString();
        // 当前登录用户（没登录则为 null）
        Long userId = UserContext.getUserId();

        log.info("[请求开始] {} {} -> {} | userId={} | 参数={}",
                httpMethod, uri, method, userId, Arrays.toString(pjp.getArgs()));

        try {
            Object result = pjp.proceed();   // 执行目标方法
            long cost = System.currentTimeMillis() - start;
            log.info("[请求结束] {} {} | 耗时={}ms", httpMethod, uri, cost);
            return result;
        } catch (Throwable e) {
            long cost = System.currentTimeMillis() - start;
            log.error("[请求异常] {} {} | 耗时={}ms | 异常={}", httpMethod, uri, cost, e.getMessage());
            throw e;
        }
    }
}