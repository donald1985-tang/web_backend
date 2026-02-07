package com.example.web_backend.common.provider;

import java.util.List;

/**
 * 用户组/角色提供者接口，用于模块间解耦
 */
public interface IUserGroupProvider {
    /**
     * 根据用户ID获取角色标识列表
     */
    List<String> getGroupsByUserId(String userId);
}
