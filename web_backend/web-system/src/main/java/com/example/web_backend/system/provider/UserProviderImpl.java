package com.example.web_backend.system.provider;

import com.example.web_backend.common.provider.IUserProvider;
import com.example.web_backend.system.entity.SysUser;
import com.example.web_backend.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class UserProviderImpl implements IUserProvider {

    private final ISysUserService userService;

    @Override
    public String getUserRealName(String userId) {
        try {
            SysUser user = userService.getById(Long.parseLong(userId));
            return user != null ? user.getNickname() : userId;
        } catch (Exception e) {
            return userId;
        }
    }

    @Override
    public String getUsername(String userId) {
        try {
            SysUser user = userService.getById(Long.parseLong(userId));
            return user != null ? user.getUsername() : userId;
        } catch (Exception e) {
            return userId;
        }
    }

    @Override
    public Map<String, String> getUserRealNames(Set<String> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return new HashMap<>();
        }

        List<Long> ids = userIds.stream()
                .map(id -> {
                    try {
                        return Long.parseLong(id);
                    } catch (Exception e) {
                        return null;
                    }
                })
                .filter(id -> id != null)
                .collect(Collectors.toList());

        if (ids.isEmpty()) {
            return new HashMap<>();
        }

        List<SysUser> users = userService.listByIds(ids);
        return users.stream().collect(Collectors.toMap(
                u -> u.getId().toString(),
                u -> u.getNickname(),
                (v1, v2) -> v1));
    }
}
