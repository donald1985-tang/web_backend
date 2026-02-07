package com.example.web_backend.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.web_backend.system.entity.SysMenu;
import com.example.web_backend.system.mapper.SysMenuMapper;
import com.example.web_backend.system.service.ISysMenuService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统菜单服务实现
 */
@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements ISysMenuService {

    @Override
    public List<SysMenu> getMenuListByUserId(Long userId) {
        // 如果是超级管理员(通常ID为1或根据逻辑匹配超级角色)，返回所有菜单
        // 处理逻辑可以在此处扩展
        return baseMapper.selectMenuListByUserId(userId);
    }

    @Override
    public List<SysMenu> getMenuListByRoleId(Long roleId) {
        return baseMapper.selectMenuListByRoleId(roleId);
    }

    @Override
    public List<SysMenu> buildMenuTree(List<SysMenu> menuList) {
        List<SysMenu> returnList = new ArrayList<>();
        List<Long> tempList = menuList.stream().map(SysMenu::getId).collect(Collectors.toList());
        for (SysMenu menu : menuList) {
            // 如果是顶级节点，则开始递归
            if (!tempList.contains(menu.getParentId())) {
                recursionFn(menuList, menu);
                returnList.add(menu);
            }
        }
        if (returnList.isEmpty()) {
            returnList = menuList;
        }
        return returnList;
    }

    @Override
    public List<SysMenu> getMenuListByParentId(Long parentId) {
        return list(
                new LambdaQueryWrapper<SysMenu>().eq(SysMenu::getParentId, parentId).orderByAsc(SysMenu::getMenuSort));
    }

    /**
     * 递归列表
     */
    private void recursionFn(List<SysMenu> list, SysMenu t) {
        // 得到子节点列表
        List<SysMenu> childList = getChildList(list, t);
        t.setChildren(childList);
        for (SysMenu tChild : childList) {
            if (hasChild(list, tChild)) {
                recursionFn(list, tChild);
            }
        }
    }

    /**
     * 得到子节点列表
     */
    private List<SysMenu> getChildList(List<SysMenu> list, SysMenu t) {
        return list.stream()
                .filter(n -> n.getParentId().equals(t.getId()))
                .collect(Collectors.toList());
    }

    /**
     * 判断是否有子节点
     */
    private boolean hasChild(List<SysMenu> list, SysMenu t) {
        return getChildList(list, t).size() > 0;
    }
}
