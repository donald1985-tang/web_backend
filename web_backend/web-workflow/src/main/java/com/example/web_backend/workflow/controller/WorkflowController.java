package com.example.web_backend.workflow.controller;

import com.example.web_backend.common.result.Result;
import com.example.web_backend.workflow.req.WorkflowActionReq;
import com.example.web_backend.workflow.vo.WorkflowRecordVO;
import com.example.web_backend.workflow.vo.WorkflowTaskVO;
import com.example.web_backend.workflow.service.IWorkflowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "工作流接口", description = "提供待办、已办、发起及任务处理功能")
@RestController
@RequestMapping("/api/workflow")
@RequiredArgsConstructor
public class WorkflowController {

    private final IWorkflowService workflowService;

    @Operation(summary = "查询待办任务")
    @GetMapping("/todo")
    public Result<List<WorkflowTaskVO>> getTodoTasks(@RequestParam String userId) {
        return Result.success(workflowService.getTodoTasks(userId));
    }

    @Operation(summary = "查询已办任务")
    @GetMapping("/done")
    public Result<List<WorkflowTaskVO>> getDoneTasks(@RequestParam String userId) {
        return Result.success(workflowService.getDoneTasks(userId));
    }

    @Operation(summary = "查询我发起的流程")
    @GetMapping("/started")
    public Result<List<WorkflowTaskVO>> getMyStartedProcesses(@RequestParam String userId) {
        return Result.success(workflowService.getMyStartedProcesses(userId));
    }

    @Operation(summary = "启动流程实例")
    @PostMapping("/start")
    public Result<String> startProcess(@RequestBody WorkflowActionReq request) {
        return Result.success(workflowService.startProcess(request));
    }

    @Operation(summary = "处理任务")
    @PostMapping("/complete")
    public Result<Void> completeTask(@RequestBody WorkflowActionReq request) {
        workflowService.completeTask(request);
        return Result.success();
    }

    @Operation(summary = "转发任务")
    @PostMapping("/delegate")
    public Result<Void> delegateTask(@RequestBody WorkflowActionReq request) {
        workflowService.delegateTask(request);
        return Result.success();
    }

    @Operation(summary = "退回任务")
    @PostMapping("/reject")
    public Result<Void> rejectTask(@RequestBody WorkflowActionReq request) {
        workflowService.rejectTask(request);
        return Result.success();
    }

    @Operation(summary = "获取流程流转记录")
    @GetMapping("/history/{processInstanceId}")
    public Result<List<WorkflowRecordVO>> getProcessHistory(
            @PathVariable String processInstanceId) {
        return Result.success(workflowService.getProcessHistory(processInstanceId));
    }

    @Operation(summary = "获取节点审核记录 (汇总)")
    @GetMapping("/approvals/{processInstanceId}")
    public Result<List<WorkflowRecordVO>> getApprovalRecords(
            @PathVariable String processInstanceId) {
        return Result.success(workflowService.getApprovalRecords(processInstanceId));
    }
}
