package com.example.web_backend.system.controller;

import com.example.web_backend.common.result.Result;
import com.example.web_backend.system.entity.SysMenu;
import com.example.web_backend.system.service.ISysMenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜单管理控制器
 */
@Tag(name = "菜单管理", description = "系统菜单权限管理接口")
@RestController
@RequestMapping("/api/system/menu")
@RequiredArgsConstructor
public class SysMenuController {

    private final ISysMenuService menuService;

    @Operation(summary = "获取菜单树结构")
    @GetMapping("/tree")
    public Result<List<SysMenu>> tree() {
        List<SysMenu> list = menuService.list();
        return Result.success(menuService.buildMenuTree(list));
    }

    @Operation(summary = "新增菜单")
    @PostMapping
    public Result<Void> save(@RequestBody SysMenu menu) {
        boolean success = menuService.save(menu);
        return success ? Result.success() : Result.error("保存失败");
    }

    @Operation(summary = "更新菜单")
    @PutMapping
    public Result<Void> update(@RequestBody SysMenu menu) {
        boolean success = menuService.updateById(menu);
        return success ? Result.success() : Result.error("更新失败");
    }

    @Operation(summary = "删除菜单")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        boolean success = menuService.removeById(id);
        return success ? Result.success() : Result.error("删除失败");
    }
}
