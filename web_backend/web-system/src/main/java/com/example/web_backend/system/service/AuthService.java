package com.example.web_backend.system.service;

import com.example.web_backend.common.result.Result;
import com.example.web_backend.system.entity.SysUser;

/**
 * 认证服务接口
 */
public interface AuthService {

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 登录结果
     */
    Result<?> login(String username, String password);

    /**
     * 用户登出
     * @return 登出结果
     */
    Result<?> logout();

    /**
     * 获取当前登录用户信息
     * @return 当前用户信息
     */
    SysUser getCurrentUser();

    /**
     * 获取当前登录用户ID
     * @return 当前用户ID
     */
    Long getCurrentUserId();
}
