package com.example.web_backend.system.controller;

import com.example.web_backend.common.result.Result;
import com.example.web_backend.system.entity.SysApi;
import com.example.web_backend.system.service.ISysApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 接口管理控制器
 */
@Tag(name = "接口管理", description = "系统后端接口资源管理接口")
@RestController
@RequestMapping("/api/system/api")
@RequiredArgsConstructor
public class SysApiController {

    private final ISysApiService apiService;

    @Operation(summary = "获取所有接口列表")
    @GetMapping("/list")
    public Result<List<SysApi>> list() {
        return Result.success(apiService.list());
    }

    @Operation(summary = "新增接口")
    @PostMapping
    public Result<Void> save(@RequestBody SysApi api) {
        boolean success = apiService.save(api);
        return success ? Result.success() : Result.error("保存失败");
    }

    @Operation(summary = "更新接口")
    @PutMapping
    public Result<Void> update(@RequestBody SysApi api) {
        boolean success = apiService.updateById(api);
        return success ? Result.success() : Result.error("更新失败");
    }

    @Operation(summary = "删除接口")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        boolean success = apiService.removeById(id);
        return success ? Result.success() : Result.error("删除失败");
    }
}
