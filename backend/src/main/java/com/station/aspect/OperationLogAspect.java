package com.station.aspect;

import com.station.entity.OperationLog;
import com.station.service.OperationLogService;
import com.station.util.JwtUtil;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 操作日志切面
 */
@Aspect
@Component
public class OperationLogAspect {

    @Autowired
    private OperationLogService operationLogService;

    @Autowired
    private JwtUtil jwtUtil;

    @Pointcut("execution(* com.station.controller.admin..*.*(..))")
    public void adminPointcut() {
    }

    @Around("adminPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes.getRequest();

        // 执行目标方法
        Object result = joinPoint.proceed();

        // 计算执行时间
        long costTime = System.currentTimeMillis() - startTime;

        // 获取操作人
        String operator = null;
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7);
            operator = jwtUtil.getUsername(token);
        }

        // 获取请求参数
        String requestBody = "{}";
        Object[] args = joinPoint.getArgs();
        if (args.length > 0) {
            Map<String, Object> params = new HashMap<>();
            for (int i = 0; i < args.length; i++) {
                if (args[i] != null && !(args[i] instanceof HttpServletRequest)) {
                    params.put("arg" + i, args[i]);
                }
            }
            if (!params.isEmpty()) {
                try {
                    com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
                    requestBody = objectMapper.writeValueAsString(params);
                } catch (Exception e) {
                    requestBody = "Failed to serialize";
                }
            }
        }

        // 获取模块名
        String module = getModuleFromUri(request.getRequestURI());

        // 创建日志记录
        OperationLog log = new OperationLog();
        log.setOperator(operator);
        log.setOperation(joinPoint.getSignature().getName());
        log.setModule(module);
        log.setRequestMethod(request.getMethod());
        log.setRequestUri(request.getRequestURI());
        log.setRequestBody(requestBody);
        log.setResponseStatus(result instanceof com.station.common.Result ?
                ((com.station.common.Result<?>) result).getCode() + "" : "UNKNOWN");
        log.setCostTime(costTime);
        log.setIpAddress(getIpAddress(request));

        // 异步保存日志
        new Thread(() -> operationLogService.addLog(log)).start();

        return result;
    }

    /**
     * 从 URI 获取模块名
     */
    private String getModuleFromUri(String uri) {
        if (uri.contains("/user")) return "用户管理";
        if (uri.contains("/train")) return "车次管理";
        if (uri.contains("/station")) return "站点管理";
        if (uri.contains("/order")) return "订单管理";
        if (uri.contains("/passenger")) return "乘客管理";
        if (uri.contains("/notice")) return "公告管理";
        if (uri.contains("/blacklist")) return "黑名单管理";
        if (uri.contains("/operation-log")) return "日志管理";
        return "其他";
    }

    /**
     * 获取 IP 地址
     */
    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("x-forwarded-for");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
