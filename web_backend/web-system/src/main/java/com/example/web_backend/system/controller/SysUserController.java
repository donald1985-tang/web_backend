package com.example.web_backend.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.web_backend.common.result.Result;
import com.example.web_backend.system.annotation.Log;
import com.example.web_backend.system.entity.SysUser;
import com.example.web_backend.system.service.ISysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统用户控制器
 */
@Tag(name = "用户管理", description = "系统用户管理接口")
@RestController
@RequestMapping("/api/system/user")
@RequiredArgsConstructor
public class SysUserController {

    private final ISysUserService userService;

    /**
     * 分页查询用户列表
     */
    @Operation(summary = "分页查询用户列表")
    @Log(title = "用户管理", businessType = Log.BusinessType.OTHER)
    @GetMapping("/page")
    public Result<Map<String, Object>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer status) {
        Page<SysUser> page = new Page<>(current, size);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();

        // 条件查询
        if (username != null && !username.isEmpty()) {
            wrapper.like(SysUser::getUsername, username);
        }
        if (status != null) {
            wrapper.eq(SysUser::getStatus, status);
        }

        // 按创建时间倒序
        wrapper.orderByDesc(SysUser::getCreateTime);

        Page<SysUser> result = userService.page(page, wrapper);

        Map<String, Object> response = new HashMap<>();
        response.put("records", result.getRecords());
        response.put("total", result.getTotal());
        response.put("current", result.getCurrent());
        response.put("size", result.getSize());
        response.put("pages", result.getPages());

        return Result.success(response);
    }

    /**
     * 根据ID查询用户
     */
    @Operation(summary = "根据ID查询用户详情")
    @Log(title = "用户管理", businessType = Log.BusinessType.OTHER)
    @GetMapping("/{id}")
    public Result<SysUser> getById(@PathVariable Long id) {
        return Result.success(userService.getById(id));
    }

    /**
     * 新增用户
     */
    @Operation(summary = "新增用户")
    @Log(title = "用户管理", businessType = Log.BusinessType.INSERT)
    @PostMapping
    public Result<SysUser> save(@RequestBody SysUser user) {
        // 检查用户名是否已存在
        if (userService.isUsernameExist(user.getUsername())) {
            return Result.error("用户名已存在");
        }

        boolean success = userService.save(user);
        return success ? Result.success(user) : Result.error("添加失败");
    }

    /**
     * 更新用户
     */
    @Operation(summary = "更新用户")
    @Log(title = "用户管理", businessType = Log.BusinessType.UPDATE)
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody SysUser user) {
        user.setId(id);
        boolean success = userService.updateById(user);

        return success ? Result.success() : Result.error("更新失败");
    }

    /**
     * 删除用户 (逻辑删除)
     */
    @Operation(summary = "删除用户")
    @Log(title = "用户管理", businessType = Log.BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        boolean success = userService.removeById(id);

        return success ? Result.success() : Result.error("删除失败");
    }

    /**
     * 根据用户名查询用户
     */
    @Operation(summary = "根据用户名查询用户")
    @Log(title = "用户管理", businessType = Log.BusinessType.OTHER)
    @GetMapping("/username/{username}")
    public Result<SysUser> getByUsername(@PathVariable String username) {
        return Result.success(userService.getUserByUsername(username));
    }

    /**
     * 分配角色
     */
    @Operation(summary = "分配用户角色")
    @Log(title = "用户管理", businessType = Log.BusinessType.GRANT)
    @PostMapping("/{userId}/roles")
    public Result<Void> assignRoles(@PathVariable Long userId, @RequestBody List<Long> roleIds) {
        boolean success = userService.assignRoles(userId, roleIds);
        return success ? Result.success() : Result.error("分配失败");
    }
}
