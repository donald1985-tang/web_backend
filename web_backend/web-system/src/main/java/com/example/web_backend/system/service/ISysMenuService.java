package com.example.web_backend.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.web_backend.system.entity.SysMenu;

import java.util.List;

/**
 * 系统菜单服务接口
 */
public interface ISysMenuService extends IService<SysMenu> {

    /**
     * 根据用户ID查询菜单列表
     * 
     * @param userId 用户ID
     * @return 菜单列表
     */
    List<SysMenu> getMenuListByUserId(Long userId);

    /**
     * 根据角色ID查询菜单列表
     * 
     * @param roleId 角色ID
     * @return 菜单列表
     */
    List<SysMenu> getMenuListByRoleId(Long roleId);

    /**
     * 构建菜单树
     * 
     * @param menuList 菜单列表
     * @return 菜单树
     */
    List<SysMenu> buildMenuTree(List<SysMenu> menuList);

    /**
     * 根据父ID查询子菜单
     * 
     * @param parentId 父菜单ID
     * @return 子菜单列表
     */
    List<SysMenu> getMenuListByParentId(Long parentId);
}
