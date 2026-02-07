package com.example.web_backend.system.interceptor;

import com.example.web_backend.system.entity.SysUser;
import com.example.web_backend.system.service.ISysUserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Token认证拦截器
 * 1. 验证token有效性
 * 2. 自动刷新token过期时间
 * 3. 将用户信息存入请求上下文
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class TokenAuthInterceptor implements HandlerInterceptor {

    private final RedisTemplate<String, Object> redisTemplate;
    private final ISysUserService sysUserService;

    // token前缀
    private static final String TOKEN_PREFIX = "Bearer ";
    // Redis中用户信息的过期时间（秒）
    private static final long USER_INFO_EXPIRE_TIME = 3600;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 获取token
        String token = getTokenFromRequest(request);
        
        if (token == null) {
            // 没有token，继续执行（某些接口可能不需要认证）
            return true;
        }

        String redisKey = "user:" + token;
        
        // 检查token是否存在
        if (!redisTemplate.hasKey(redisKey)) {
            log.warn("Token验证失败: token不存在或已过期");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"code\":401,\"message\":\"token无效或已过期\"}");
            return false;
        }

        // 获取用户信息
        Map<String, Object> userInfo = (Map<String, Object>) redisTemplate.opsForValue().get(redisKey);
        if (userInfo == null) {
            log.warn("Token验证失败: 用户信息不存在");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"code\":401,\"message\":\"用户信息不存在\"}");
            return false;
        }

        // 检查用户状态
        Long userId = (Long) userInfo.get("id");
        SysUser user = sysUserService.getById(userId);
        if (user == null || user.getStatus() != 1) {
            log.warn("Token验证失败: 用户不存在或已被禁用");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"code\":401,\"message\":\"用户不存在或已被禁用\"}");
            return false;
        }

        // 刷新token过期时间
        redisTemplate.expire(redisKey, USER_INFO_EXPIRE_TIME, TimeUnit.SECONDS);
        log.debug("Token过期时间已刷新: {}", token);

        // 将用户信息存入请求属性，供后续使用
        request.setAttribute("currentUser", user);
        request.setAttribute("currentUserId", userId);
        request.setAttribute("currentToken", token);

        return true;
    }

    /**
     * 从请求中获取token
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        // 1. 从Authorization头获取
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith(TOKEN_PREFIX)) {
            return authHeader.substring(TOKEN_PREFIX.length());
        }

        // 2. 从请求参数获取
        String tokenParam = request.getParameter("token");
        if (tokenParam != null && !tokenParam.trim().isEmpty()) {
            return tokenParam.trim();
        }

        return null;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 清理请求属性
        request.removeAttribute("currentUser");
        request.removeAttribute("currentUserId");
        request.removeAttribute("currentToken");
    }
}