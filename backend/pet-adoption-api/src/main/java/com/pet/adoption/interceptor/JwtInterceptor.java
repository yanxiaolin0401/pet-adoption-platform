package com.pet.adoption.interceptor;

import com.pet.adoption.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;
import java.util.List;

/**
 * JWT认证拦截器
 * 拦截需要认证的请求，验证Token有效性
 *
 * @author sunhui
 * @since 1.0.0
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    private static JwtUtil jwtUtil;

    @Autowired
    public void setJwtUtil(JwtUtil jwtUtil) {
        JwtInterceptor.jwtUtil = jwtUtil;
    }

    private static final ThreadLocal<Long> currentUserId = new ThreadLocal<>();
    private static final ThreadLocal<String> currentUserRole = new ThreadLocal<>();

    /**
     * 不需要认证的路径
     * 注意：只对GET请求放行，POST/PUT/DELETE需要认证
     */
    private static final List<String> EXCLUDE_PATHS = Arrays.asList(
            "/auth/login",
            "/auth/register",
            "/health",
            "/images/",
            "/admin/system/backups/"
    );

    /**
     * 只读路径（仅GET请求放行）
     */
    private static final List<String> READ_ONLY_PATHS = Arrays.asList(
            "/pets",
            "/articles",
            "/carousels",
            "/posts"
    );

    /**
     * 请求处理前执行
     *
     * @param request  HTTP请求
     * @param response HTTP响应
     * @param handler  处理器
     * @return true-放行 false-拦截
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 使用servletPath，避免包含context-path(/api)导致白名单匹配失败
        String requestPath = request.getServletPath();
        String method = request.getMethod();

        // 如果是OPTIONS请求，直接放行
        if ("OPTIONS".equals(method)) {
            return true;
        }

        // 检查是否在白名单中
        if (isExcludePath(requestPath)) {
            return true;
        }

        // 检查是否为只读路径的GET请求
        if (isReadOnlyPath(requestPath, method)) {
            return true;
        }

        // 获取Token
        String token = request.getHeader("Authorization");
        if (token == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"未登录或登录已过期\"}");
            return false;
        }

        // 移除Bearer前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 验证Token
        if (!jwtUtil.validate(token)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"Token无效或已过期\"}");
            return false;
        }

        // 解析用户信息并设置到请求属性中
        Long userId = jwtUtil.getUserId(token);
        String role = jwtUtil.getRole(token);
        request.setAttribute("userId", userId);
        request.setAttribute("userRole", role);

        // 设置到ThreadLocal中供后续使用
        currentUserId.set(userId);
        currentUserRole.set(role);

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 清理ThreadLocal
        currentUserId.remove();
        currentUserRole.remove();
    }

    public static Long getCurrentUserId() {
        return currentUserId.get();
    }

    public static String getCurrentUserRole() {
        return currentUserRole.get();
    }

    /**
     * 检查路径是否在白名单中
     *
     * @param requestPath 请求路径
     * @return true-在白名单 false-不在白名单
     */
    private boolean isExcludePath(String requestPath) {
        // 检查完全排除的路径
        for (String excludePath : EXCLUDE_PATHS) {
            if (requestPath.startsWith(excludePath)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 检查是否为只读路径且为GET请求
     */
    private boolean isReadOnlyPath(String requestPath, String method) {
        if (!"GET".equals(method)) {
            return false;
        }
        for (String readOnlyPath : READ_ONLY_PATHS) {
            if (requestPath.startsWith(readOnlyPath)) {
                return true;
            }
        }
        return false;
    }
}
