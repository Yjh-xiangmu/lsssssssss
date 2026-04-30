package com.volunteer.volunteersystem.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.volunteer.volunteersystem.common.Result;
import com.volunteer.volunteersystem.utils.JwtUtil;
import com.volunteer.volunteersystem.utils.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 放行预检请求（CORS preflight）
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 从请求头获取 Token
        String token = null;
        String headerToken = request.getHeader("Authorization");
        if (headerToken != null && headerToken.startsWith("Bearer ")) {
            token = headerToken.substring(7);
        } else {
            String queryToken = request.getParameter("token");
            if (queryToken != null && !queryToken.isEmpty()) {
                token = queryToken;
            }
        }

        if (token == null) {
            writeErrorResponse(response, 401, "未登录或 Token 已过期，请重新登录");
            return false;
        }

        // 校验 Token 有效性
        if (!jwtUtil.validateToken(token)) {
            writeErrorResponse(response, 401, "Token 无效或已过期，请重新登录");
            return false;
        }

        // 从 Token 中提取用户信息
        Long userId = jwtUtil.getUserIdFromToken(token);
        Integer userType = jwtUtil.getUserTypeFromToken(token);

        // Verify token exists in Redis Hash (not expired or invalidated)
        String loginKey = "login:" + userId;
        Object storedValue = redisTemplate.opsForHash().get(loginKey, token);
        if (storedValue == null) {
            writeErrorResponse(response, 401, "登录已过期，请重新登录");
            return false;
        }

        // Renew TTL on each valid request
        redisTemplate.expire(loginKey, 12, java.util.concurrent.TimeUnit.HOURS);

        // 将用户信息存入请求属性，供 Controller 使用
        request.setAttribute("currentUserId", userId);
        request.setAttribute("currentUserType", userType);

        // 同时存入 UserContext（ThreadLocal），方便业务层直接获取
        UserContext.setCurrentUserId(userId);
        UserContext.setCurrentUserType(userType);

        // 基于路径的角色权限校验
        String uri = request.getRequestURI();
        if (!checkPermission(uri, userType)) {
            writeErrorResponse(response, 403, "权限不足，无法访问该接口");
            return false;
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    /**
     * 基于接口路径的角色权限校验
     * /api/admin/** 仅管理员(userType=3)可访问
     * /api/organizer/** 仅组织者(userType=2)和管理员(userType=3)可访问
     * /api/user/**、/api/activity/**、/api/enrollment/** 等所有已登录用户均可访问
     */
    private boolean checkPermission(String uri, Integer userType) {
        if (uri.startsWith("/api/admin")) {
            return userType == 3;
        }
        if (uri.startsWith("/api/organizer")) {
            return userType == 2 || userType == 3;
        }
        return true;
    }

    /**
     * 向客户端写入错误响应（JSON 格式）
     */
    private void writeErrorResponse(HttpServletResponse response, int code, String message) throws Exception {
        response.setStatus(code);
        response.setContentType("application/json;charset=UTF-8");
        Result<?> result = Result.error(message);
        result.setCode(code);
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
