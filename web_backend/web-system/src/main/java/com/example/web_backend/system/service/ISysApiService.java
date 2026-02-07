package com.example.web_backend.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.web_backend.system.entity.SysApi;

import java.util.List;

/**
 * 系统接口服务接口
 */
public interface ISysApiService extends IService<SysApi> {

    /**
     * 根据用户ID查询接口列表
     * 
     * @param userId 用户ID
     * @return 接口列表
     */
    List<SysApi> getApiListByUserId(Long userId);

    /**
     * 根据角色ID查询接口列表
     * 
     * @param roleId 角色ID
     * @return 接口列表
     */
    List<SysApi> getApiListByRoleId(Long roleId);

    /**
     * 检查用户是否有接口权限
     * 
     * @param userId    用户ID
     * @param apiPath   接口路径
     * @param apiMethod 请求方法
     * @return true-有权限, false-无权限
     */
    boolean checkApiPermission(Long userId, String apiPath, String apiMethod);
}
