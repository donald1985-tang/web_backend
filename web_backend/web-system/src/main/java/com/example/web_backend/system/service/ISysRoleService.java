package com.example.web_backend.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.web_backend.system.entity.SysRole;

import java.util.List;

/**
 * 系统角色服务接口
 */
public interface ISysRoleService extends IService<SysRole> {

    /**
     * 根据用户ID查询角色列表
     */
    List<SysRole> getRoleListByUserId(Long userId);

    /**
     * 分配菜单给角色
     */
    boolean assignMenus(Long roleId, List<Long> menuIds);

    /**
     * 分配接口给角色
     */
    boolean assignApis(Long roleId, List<Long> apiIds);
}
