package com.example.web_backend.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.web_backend.system.entity.SysApi;
import com.example.web_backend.system.mapper.SysApiMapper;
import com.example.web_backend.system.service.ISysApiService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统接口服务实现
 */
@Service
public class SysApiServiceImpl extends ServiceImpl<SysApiMapper, SysApi> implements ISysApiService {

    @Override
    public List<SysApi> getApiListByUserId(Long userId) {
        return baseMapper.selectApiListByUserId(userId);
    }

    @Override
    public List<SysApi> getApiListByRoleId(Long roleId) {
        return baseMapper.selectApiListByRoleId(roleId);
    }

    @Override
    public boolean checkApiPermission(Long userId, String apiPath, String apiMethod) {
        // 获取用户拥有的所有接口
        List<SysApi> apis = getApiListByUserId(userId);
        // 匹配当前请求路径和方法
        return apis.stream()
                .anyMatch(api -> apiPath.equals(api.getApiPath()) && apiMethod.equalsIgnoreCase(api.getApiMethod()));
    }
}
