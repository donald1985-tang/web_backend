package com.example.web_backend.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.web_backend.system.entity.SysApi;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统接口 Mapper
 */
@Mapper
public interface SysApiMapper extends BaseMapper<SysApi> {

    /**
     * 根据用户ID查询接口列表
     * 
     * @param userId 用户ID
     * @return 接口列表
     */
    List<SysApi> selectApiListByUserId(@Param("userId") Long userId);

    /**
     * 根据角色ID查询接口列表
     * 
     * @param roleId 角色ID
     * @return 接口列表
     */
    List<SysApi> selectApiListByRoleId(@Param("roleId") Long roleId);
}
