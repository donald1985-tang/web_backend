package com.example.web_backend.system.aspect;

import com.alibaba.fastjson2.JSON;
import com.example.web_backend.common.result.Result;
import com.example.web_backend.system.annotation.Log;
import com.example.web_backend.system.entity.SysLog;
import com.example.web_backend.system.service.AuthService;
import com.example.web_backend.system.service.ISysLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.Map;

@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class LogAspect {

    private final ISysLogService logService;
    private final AuthService authService;

    private static final ThreadLocal<Long> startTime = new ThreadLocal<>();

    @Before("@annotation(controllerLog)")
    public void doBefore(JoinPoint joinPoint, Log controllerLog) {
        startTime.set(System.currentTimeMillis());
    }

    @AfterReturning(pointcut = "@annotation(controllerLog)", returning = "jsonResult")
    public void doAfterReturning(JoinPoint joinPoint, Log controllerLog, Object jsonResult) {
        handleLog(joinPoint, controllerLog, null, jsonResult);
    }

    @AfterThrowing(pointcut = "@annotation(controllerLog)", throwing = "e")
    public void doAfterThrowing(JoinPoint joinPoint, Log controllerLog, Exception e) {
        handleLog(joinPoint, controllerLog, e, null);
    }

    protected void handleLog(JoinPoint joinPoint, Log controllerLog, Exception e, Object jsonResult) {
        try {
            SysLog sysLog = new SysLog();

            sysLog.setStatus(0);
            if (e != null) {
                sysLog.setStatus(1);
                sysLog.setErrorMsg(e.getMessage());
            }

            String ip = getIpAddr();
            sysLog.setOperIp(ip);
            sysLog.setOperUrl(getRequestURI());

            sysLog.setTitle(controllerLog.title());
            sysLog.setBusinessType(controllerLog.businessType().name());
            sysLog.setOperatorType(controllerLog.operatorType().name());

            // 设置操作人信息
            if (authService.getCurrentUser() != null) {
                sysLog.setOperName(authService.getCurrentUser().getNickname());
            }

            if (controllerLog.isSaveRequestData()) {
                setRequestValue(joinPoint, sysLog);
            }
            if (controllerLog.isSaveResponseData() && jsonResult != null) {
                sysLog.setJsonResult(JSON.toJSONString(jsonResult));
            }

            Long costTime = System.currentTimeMillis() - startTime.get();
            sysLog.setCostTime(LocalDateTime.now().plusNanos(costTime * 1000000));
            sysLog.setOperTime(LocalDateTime.now());

            logService.save(sysLog);
        } catch (Exception exp) {
            log.error("日志记录异常: {}", exp.getMessage(), exp);
        } finally {
            startTime.remove();
        }
    }

    private void setRequestValue(JoinPoint joinPoint, SysLog sysLog) {
        try {
            String className = joinPoint.getTarget().getClass().getName();
            String methodName = joinPoint.getSignature().getName();
            sysLog.setMethod(className + "." + methodName);
            sysLog.setRequestMethod(getRequest().getMethod());

            Object[] args = joinPoint.getArgs();
            if (args != null && args.length > 0) {
                String params = JSON.toJSONString(args);
                if (params.length() > 2000) {
                    params = params.substring(0, 2000) + "...";
                }
                sysLog.setOperParam(params);
            }
        } catch (Exception e) {
            log.error("设置请求参数异常: {}", e.getMessage());
        }
    }

    private HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }

    private String getRequestURI() {
        HttpServletRequest request = getRequest();
        return request != null ? request.getRequestURI() : "";
    }

    private String getIpAddr() {
        HttpServletRequest request = getRequest();
        if (request == null) {
            return "unknown";
        }
        String ip = request.getHeader("x-forwarded-for");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return "0:0:0:0:0:0:0:1".equals(ip) ? "127.0.0.1" : ip;
    }
}
