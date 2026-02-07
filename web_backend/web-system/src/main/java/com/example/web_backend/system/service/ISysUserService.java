package com.example.web_backend.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.web_backend.system.entity.SysUser;

import java.util.List;

/**
 * 系统用户服务接口
 */
public interface ISysUserService extends IService<SysUser> {

    /**
     * 根据用户名查询用户
     */
    SysUser getUserByUsername(String username);

    /**
     * 检查用户名是否存在
     */
    boolean isUsernameExist(String username);

    /**
     * 分配角色给用户
     */
    boolean assignRoles(Long userId, List<Long> roleIds);
}
