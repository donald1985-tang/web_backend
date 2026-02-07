package com.example.web_backend.system.controller;

import com.example.web_backend.common.result.Result;
import com.example.web_backend.system.entity.SysRole;
import com.example.web_backend.system.service.ISysRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统角色控制器
 */
@Tag(name = "角色管理", description = "系统角色管理接口")
@RestController
@RequestMapping("/api/system/role")
@RequiredArgsConstructor
public class SysRoleController {

    private final ISysRoleService roleService;

    @Operation(summary = "获取所有角色列表")
    @GetMapping("/list")
    public Result<List<SysRole>> list() {
        return Result.success(roleService.list());
    }

    @Operation(summary = "新增角色")
    @PostMapping
    public Result<Void> save(@RequestBody SysRole role) {
        boolean success = roleService.save(role);
        return success ? Result.success() : Result.error("保存失败");
    }

    @Operation(summary = "更新角色")
    @PutMapping
    public Result<Void> update(@RequestBody SysRole role) {
        boolean success = roleService.updateById(role);
        return success ? Result.success() : Result.error("更新失败");
    }

    @Operation(summary = "删除角色")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        boolean success = roleService.removeById(id);
        return success ? Result.success() : Result.error("删除失败");
    }

    /**
     * 分配菜单
     */
    @Operation(summary = "角色分配菜单权限")
    @PostMapping("/{roleId}/menus")
    public Result<Void> assignMenus(@PathVariable Long roleId, @RequestBody List<Long> menuIds) {
        boolean success = roleService.assignMenus(roleId, menuIds);
        return success ? Result.success() : Result.error("分配失败");
    }

    /**
     * 分配接口
     */
    @Operation(summary = "角色分配接口权限")
    @PostMapping("/{roleId}/apis")
    public Result<Void> assignApis(@PathVariable Long roleId, @RequestBody List<Long> apiIds) {
        boolean success = roleService.assignApis(roleId, apiIds);
        return success ? Result.success() : Result.error("分配失败");
    }
}
