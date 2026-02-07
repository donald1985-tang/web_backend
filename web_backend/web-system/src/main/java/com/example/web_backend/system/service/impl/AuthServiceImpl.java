package com.example.web_backend.system.service.impl;

import com.example.web_backend.common.result.Result;
import com.example.web_backend.system.entity.SysUser;
import com.example.web_backend.system.service.AuthService;
import com.example.web_backend.system.service.ISysUserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 认证服务实现类
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final ISysUserService sysUserService;
    private final RedisTemplate<String, Object> redisTemplate;

    // token前缀
    private static final String TOKEN_PREFIX = "Bearer ";
    // Redis中用户信息的过期时间（秒）
    private static final long USER_INFO_EXPIRE_TIME = 3600;

    @Override
    public Result<?> login(String username, String password) {
        SysUser user = sysUserService.getUserByUsername(username);
        if (user == null) {
            return Result.error("用户名或密码错误");
        }

        String passwordEncoder = user.getPassword();
        if (!passwordEncoder.equals(password)) {
            return Result.error("用户名或密码错误");
        }

        if (user.getStatus() != 1) {
            return Result.error("用户已被禁用");
        }

        String token = UUID.randomUUID().toString();

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("nickname", user.getNickname());
        userInfo.put("status", user.getStatus());

        try {
            redisTemplate.opsForValue().set("user:" + token, userInfo, USER_INFO_EXPIRE_TIME, TimeUnit.SECONDS);
            System.out.println("用户信息已成功保存到Redis");
        } catch (Exception e) {
            System.out.println("Redis连接失败，用户信息未保存到Redis: " + e.getMessage());
        }

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", userInfo);
        result.put("message", "登录成功");

        return Result.success(result);
    }

    @Override
    public Result<?> logout() {
        HttpServletRequest request = getCurrentRequest();
        if (request != null) {
            String token = (String) request.getAttribute("currentToken");
            if (token != null) {
                redisTemplate.delete("user:" + token);
                System.out.println("用户登出，token已删除: " + token);
            }
        }
        return Result.success("登出成功");
    }

    /**
     * 获取当前登录用户信息
     */
    public SysUser getCurrentUser() {
        HttpServletRequest request = getCurrentRequest();
        if (request != null) {
            return (SysUser) request.getAttribute("currentUser");
        }
        return null;
    }

    /**
     * 获取当前登录用户ID
     */
    public Long getCurrentUserId() {
        HttpServletRequest request = getCurrentRequest();
        if (request != null) {
            return (Long) request.getAttribute("currentUserId");
        }
        return null;
    }

    /**
     * 获取当前请求
     */
    private HttpServletRequest getCurrentRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }
}
