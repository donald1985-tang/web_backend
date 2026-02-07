package com.example.web_backend.system.provider;

import com.example.web_backend.common.provider.IUserGroupProvider;
import com.example.web_backend.system.entity.SysRole;
import com.example.web_backend.system.service.ISysRoleService;
import com.example.web_backend.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class UserGroupProviderImpl implements IUserGroupProvider {

    private final ISysRoleService roleService;
    private final ISysUserService userService;

    @Override
    public List<String> getGroupsByUserId(String userId) {
        Long id = null;
        try {
            id = Long.parseLong(userId);
        } catch (NumberFormatException e) {
            // 如果不是数字，尝试作为用户名查找
            com.example.web_backend.system.entity.SysUser user = userService.getUserByUsername(userId);
            if (user != null) {
                id = user.getId();
            }
        }

        if (id != null) {
            List<SysRole> roles = roleService.getRoleListByUserId(id);
            if (roles != null) {
                return roles.stream()
                        .map(role -> role.getId().toString())
                        .collect(Collectors.toList());
            }
        }
        return new java.util.ArrayList<>();
    }
}
