package com.example.web_backend.system.controller;

import com.example.web_backend.common.result.Result;
import com.sun.management.OperatingSystemMXBean;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.lang.management.ManagementFactory;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 系统健康检查控制器
 */
@Tag(name = "系统接口", description = "系统健康检查与基础信息接口")
@RestController
@RequestMapping("/")
public class SystemController {

    @Operation(summary = "系统状态")
    @GetMapping
    public Result<Map<String, Object>> status() {
        Map<String, Object> stats = new HashMap<>();

        // 服务状态
        stats.put("status", "UP");
        stats.put("timestamp", LocalDateTime.now());

        // 内存和CPU信息获取
        OperatingSystemMXBean osBean = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
        Runtime runtime = Runtime.getRuntime();

        // JVM 内存 (MB)
        long jvmTotal = runtime.totalMemory() / 1024 / 1024;
        long jvmFree = runtime.freeMemory() / 1024 / 1024;
        long jvmUsed = jvmTotal - jvmFree;

        // 系统内存 (MB)
        long physicalTotal = osBean.getTotalMemorySize() / 1024 / 1024;
        long physicalFree = osBean.getFreeMemorySize() / 1024 / 1024;
        long physicalUsed = physicalTotal - physicalFree;

        Map<String, Object> memory = new HashMap<>();
        Map<String, Object> jvmMem = new HashMap<>();
        jvmMem.put("total", jvmTotal + "MB");
        jvmMem.put("used", jvmUsed + "MB");
        jvmMem.put("free", jvmFree + "MB");

        Map<String, Object> sysMem = new HashMap<>();
        sysMem.put("total", physicalTotal + "MB");
        sysMem.put("used", physicalUsed + "MB");
        sysMem.put("free", physicalFree + "MB");

        memory.put("jvm", jvmMem);
        memory.put("system", sysMem);
        stats.put("memory", memory);

        // CPU情况
        double systemCpuLoad = osBean.getCpuLoad() * 100;
        double processCpuLoad = osBean.getProcessCpuLoad() * 100;

        Map<String, Object> cpu = new HashMap<>();
        cpu.put("systemLoad", String.format("%.2f%%", systemCpuLoad));
        cpu.put("processLoad", String.format("%.2f%%", processCpuLoad));
        stats.put("cpu", cpu);

        return Result.success(stats);
    }

    @GetMapping("/api/system/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "UP");
        result.put("message", "系统运行正常");
        result.put("timestamp", LocalDateTime.now());
        result.put("module", "web-system");
        return Result.success(result);
    }

    @Operation(summary = "获取系统信息")
    @GetMapping("/info")
    public Result<Map<String, Object>> info() {
        Map<String, Object> result = new HashMap<>();
        result.put("application", "web_backend");
        result.put("version", "0.0.1-SNAPSHOT");
        result.put("modules", new String[] { "web-common", "web-system", "web-workflow" });
        result.put("database", "web_backend_db");
        return Result.success(result);
    }
}
