package com.example.web_backend.common.provider;

import java.util.Map;
import java.util.Set;

/**
 * 用户信息提供者接口，用于解决跨模块调用问题
 */
public interface IUserProvider {

    /**
     * 根据用户 ID 获取用户姓名（展示名/昵称）
     */
    String getUserRealName(String userId);

    /**
     * 根据用户 ID 获取用户名（账号）
     */
    String getUsername(String userId);

    /**
     * 批量获取用户名称信息 (Key: userId, Value: 实名/展示名)
     */
    Map<String, String> getUserRealNames(Set<String> userIds);
}
