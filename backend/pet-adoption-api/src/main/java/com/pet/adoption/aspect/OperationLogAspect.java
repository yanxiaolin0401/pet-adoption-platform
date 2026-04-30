package com.pet.adoption.aspect;

import com.pet.adoption.entity.OperationLog;
import com.pet.adoption.interceptor.JwtInterceptor;
import com.pet.adoption.repository.OperationLogRepository;
import com.pet.adoption.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.HashMap;
import java.util.Map;

/**
 * 操作日志切面
 * 自动记录管理员的操作日志
 *
 * @author sunhui
 * @since 1.0.0
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final OperationLogRepository operationLogRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    /**
     * 切入点：所有管理员操作
     */
    @Pointcut("execution(* com.pet.adoption.controller.*Controller.*(..)) && " +
               "@within(org.springframework.web.bind.annotation.RestController)")
    public void controllerPointcut() {}

    @Around("controllerPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = null;
        String status = "SUCCESS";
        String errorMsg = null;

        try {
            result = joinPoint.proceed();
            return result;
        } catch (Exception e) {
            status = "FAIL";
            errorMsg = e.getMessage();
            throw e;
        } finally {
            try {
                // 只记录管理员操作和写操作
                HttpServletRequest request = getRequest();
                if (request != null && shouldLog(request)) {
                    saveLog(joinPoint, request, status, errorMsg, System.currentTimeMillis() - startTime);
                }
            } catch (Exception e) {
                log.error("保存操作日志失败", e);
            }
        }
    }

    private boolean shouldLog(HttpServletRequest request) {
        String method = request.getMethod();
        String uri = request.getRequestURI();

        // 只记录POST/PUT/DELETE操作
        if (!"POST".equals(method) && !"PUT".equals(method) && !"DELETE".equals(method)) {
            return false;
        }

        // 只记录管理员操作
        if (!uri.startsWith("/api/admin/")) {
            return false;
        }

        // 排除登录等操作
        if (uri.contains("/login") || uri.contains("/register")) {
            return false;
        }

        return true;
    }

    private void saveLog(ProceedingJoinPoint joinPoint, HttpServletRequest request,
                         String status, String errorMsg, long duration) {
        Long userId = JwtInterceptor.getCurrentUserId();
        if (userId == null) {
            return;
        }

        String userName = "未知";
        try {
            userRepository.findById(userId).ifPresent(user -> {
            });
        } catch (Exception e) {
            // ignore
        }

        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String module = extractModule(className);
        String action = extractAction(request.getMethod());
        String description = buildDescription(methodName, module);

        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setUserName(userName);
        log.setAction(action);
        log.setModule(module);
        log.setDescription(description);
        log.setRequestUrl(request.getRequestURI());
        log.setRequestMethod(request.getMethod());
        log.setIpAddress(getClientIp(request));
        log.setStatus(status);
        log.setErrorMsg(errorMsg);

        // 记录请求参数
        try {
            Object[] args = joinPoint.getArgs();
            if (args != null && args.length > 0) {
                Map<String, Object> params = new HashMap<>();
                for (int i = 0; i < args.length; i++) {
                    Object arg = args[i];
                    if (arg != null && !arg.getClass().getName().contains("HttpServletRequest")) {
                        params.put("arg" + i, arg.toString());
                    }
                }
                if (!params.isEmpty()) {
                    log.setRequestParams(objectMapper.writeValueAsString(params));
                }
            }
        } catch (Exception e) {
            // ignore
        }

        operationLogRepository.save(log);
    }

    private String extractModule(String className) {
        if (className.contains("Pet")) return "PET";
        if (className.contains("User")) return "USER";
        if (className.contains("Adoption")) return "ADOPTION";
        if (className.contains("Article")) return "ARTICLE";
        if (className.contains("Post")) return "POST";
        if (className.contains("Complaint")) return "COMPLAINT";
        if (className.contains("Consultation")) return "CONSULTATION";
        if (className.contains("Carousel")) return "CAROUSEL";
        if (className.contains("System")) return "SYSTEM";
        return "OTHER";
    }

    private String extractAction(String method) {
        switch (method) {
            case "POST": return "CREATE";
            case "PUT": return "UPDATE";
            case "DELETE": return "DELETE";
            default: return "OTHER";
        }
    }

    private String buildDescription(String methodName, String module) {
        String action = methodName.startsWith("create") || methodName.startsWith("add") || methodName.startsWith("save") ? "创建" :
                       methodName.startsWith("update") || methodName.startsWith("edit") ? "更新" :
                       methodName.startsWith("delete") || methodName.startsWith("remove") ? "删除" :
                       methodName.startsWith("approve") ? "审批通过" :
                       methodName.startsWith("reject") ? "审批拒绝" :
                       methodName.startsWith("reply") ? "回复" :
                       methodName.startsWith("close") ? "关闭" : "操作";
        return action + module;
    }

    private HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
