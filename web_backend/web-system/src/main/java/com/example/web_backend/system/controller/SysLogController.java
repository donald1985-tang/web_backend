package com.example.web_backend.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.web_backend.common.result.Result;
import com.example.web_backend.system.entity.SysLog;
import com.example.web_backend.system.service.ISysLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Tag(name = "日志管理", description = "系统日志管理接口")
@RestController
@RequestMapping("/api/system/log")
@RequiredArgsConstructor
public class SysLogController {

    private final ISysLogService logService;

    @Operation(summary = "分页查询日志列表")
    @GetMapping("/page")
    public Result<Map<String, Object>> page(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String operName) {
        Page<SysLog> page = new Page<>(current, size);
        LambdaQueryWrapper<SysLog> wrapper = new LambdaQueryWrapper<>();

        if (title != null && !title.isEmpty()) {
            wrapper.like(SysLog::getTitle, title);
        }
        if (operName != null && !operName.isEmpty()) {
            wrapper.like(SysLog::getOperName, operName);
        }

        wrapper.orderByDesc(SysLog::getOperTime);

        Page<SysLog> result = logService.page(page, wrapper);

        Map<String, Object> response = new HashMap<>();
        response.put("records", result.getRecords());
        response.put("total", result.getTotal());
        response.put("current", result.getCurrent());
        response.put("size", result.getSize());
        response.put("pages", result.getPages());

        return Result.success(response);
    }

    @Operation(summary = "根据ID查询日志详情")
    @GetMapping("/{id}")
    public Result<SysLog> getById(@PathVariable Long id) {
        return Result.success(logService.getById(id));
    }

    @Operation(summary = "删除日志")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        boolean success = logService.removeById(id);
        return success ? Result.success() : Result.error("删除失败");
    }
}
