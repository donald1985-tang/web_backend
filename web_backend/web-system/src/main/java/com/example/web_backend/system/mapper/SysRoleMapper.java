package com.example.web_backend.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.web_backend.system.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统角色 Mapper
 */
@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {
    // BaseMapper 已提供基础 CRUD 方法
    // 可以在这里添加自定义方法
}
