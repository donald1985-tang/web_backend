package com.example.web_backend.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.web_backend.system.entity.SysRole;
import com.example.web_backend.system.entity.SysRoleMenu;
import com.example.web_backend.system.entity.SysRoleApi;
import com.example.web_backend.system.mapper.SysRoleMapper;
import com.example.web_backend.system.mapper.SysRoleMenuMapper;
import com.example.web_backend.system.mapper.SysRoleApiMapper;
import com.example.web_backend.system.service.ISysRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统角色服务实现
 */
@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements ISysRoleService {

    private final SysRoleMenuMapper roleMenuMapper;
    private final SysRoleApiMapper roleApiMapper;

    @Override
    public List<SysRole> getRoleListByUserId(Long userId) {
        // 这里需要实现通过用户ID查询角色的逻辑，通常需要一个通用的DAO或利用BaseMapper
        // 此处暂且假设Mapper中有对应查询
        return null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignMenus(Long roleId, List<Long> menuIds) {
        // 1. 删除旧关联
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, roleId));
        // 2. 插入新关联
        if (menuIds != null && !menuIds.isEmpty()) {
            for (Long menuId : menuIds) {
                SysRoleMenu rm = new SysRoleMenu();
                rm.setRoleId(roleId);
                rm.setMenuId(menuId);
                roleMenuMapper.insert(rm);
            }
        }
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignApis(Long roleId, List<Long> apiIds) {
        // 1. 删除旧关联
        roleApiMapper.delete(new LambdaQueryWrapper<SysRoleApi>().eq(SysRoleApi::getRoleId, roleId));
        // 2. 插入新关联
        if (apiIds != null && !apiIds.isEmpty()) {
            for (Long apiId : apiIds) {
                SysRoleApi ra = new SysRoleApi();
                ra.setRoleId(roleId);
                ra.setApiId(apiId);
                roleApiMapper.insert(ra);
            }
        }
        return true;
    }
}
