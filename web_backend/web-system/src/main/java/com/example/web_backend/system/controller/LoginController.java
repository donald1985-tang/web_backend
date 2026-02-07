package com.example.web_backend.system.controller;

import com.example.web_backend.common.result.Result;
import com.example.web_backend.system.annotation.Log;
import com.example.web_backend.system.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 登录控制器
 */
@RestController
@RequestMapping("/api/auth")
public class LoginController {

    @Autowired
    private AuthService authService;

    /**
     * 用户登录
     * @param loginInfo 登录信息，包含username和password
     * @return 登录结果
     */
    @Log(title = "用户登录")
    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, String> loginInfo) {
        String username = loginInfo.get("username");
        String password = loginInfo.get("password");
        return authService.login(username, password);
    }

    /**
     * 用户登出
     * @return 登出结果
     */
    @Log(title = "用户登出")
    @PostMapping("/logout")
    public Result<?> logout() {
        return authService.logout();
    }
}
