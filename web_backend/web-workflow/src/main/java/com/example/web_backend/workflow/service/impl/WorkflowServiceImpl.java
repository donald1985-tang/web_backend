package com.example.web_backend.workflow.service.impl;

import com.example.web_backend.common.provider.IUserGroupProvider;
import com.example.web_backend.common.provider.IUserProvider;
import com.example.web_backend.workflow.req.WorkflowActionReq;
import com.example.web_backend.workflow.vo.WorkflowRecordVO;
import com.example.web_backend.workflow.vo.WorkflowTaskVO;
import com.example.web_backend.workflow.service.IWorkflowService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.*;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashMap;
import java.util.stream.Collectors;
import java.util.ArrayList;

@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowServiceImpl implements IWorkflowService {

    private final RuntimeService runtimeService;
    private final TaskService taskService;
    private final HistoryService historyService;
    private final RepositoryService repositoryService;
    private final IdentityService identityService;
    private final IUserGroupProvider userGroupProvider;
    private final IUserProvider userProvider;

    @Override
    public List<WorkflowTaskVO> getTodoTasks(String userId) {
        // 自动获取用户角色列表
        List<String> groupIds = userGroupProvider.getGroupsByUserId(userId);

        var query = taskService.createTaskQuery();
        if (groupIds != null && !groupIds.isEmpty()) {
            query.or()
                    .taskCandidateOrAssigned(userId)
                    .taskCandidateGroupIn(groupIds)
                    .endOr();
        } else {
            query.taskCandidateOrAssigned(userId);
        }

        List<Task> tasks = query.orderByTaskCreateTime().desc().list();
        return tasks.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public List<WorkflowTaskVO> getDoneTasks(String userId) {
        List<HistoricTaskInstance> tasks = historyService.createHistoricTaskInstanceQuery()
                .taskAssignee(userId)
                .finished()
                .orderByHistoricTaskInstanceEndTime().desc()
                .list();
        return tasks.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    public List<WorkflowTaskVO> getMyStartedProcesses(String userId) {
        List<HistoricProcessInstance> instances = historyService.createHistoricProcessInstanceQuery()
                .startedBy(userId)
                .orderByProcessInstanceStartTime().desc()
                .list();

        return instances.stream().map(instance -> {
            WorkflowTaskVO vo = new WorkflowTaskVO();
            vo.setProcessInstanceId(instance.getId());
            vo.setProcessDefinitionId(instance.getProcessDefinitionId());
            vo.setBusinessKey(instance.getBusinessKey());
            vo.setCreateTime(instance.getStartTime());
            vo.setEndTime(instance.getEndTime());
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public String startProcess(WorkflowActionReq request) {
        log.info("Starting process: {}, user: {}", request.getProcessDefinitionKey(), request.getAssignee());
        // 设置流程发起人
        if (request.getAssignee() != null) {
            identityService.setAuthenticatedUserId(request.getAssignee());
            // 将 assignee 放入流程变量，以便流程定义中使用 ${assignee}
            if (request.getVariables() == null) {
                request.setVariables(new HashMap<>());
            }
            request.getVariables().put("assignee", request.getAssignee());
        }

        ProcessInstance instance = runtimeService.startProcessInstanceByKey(
                request.getProcessDefinitionKey(),
                request.getBusinessKey(),
                request.getVariables());

        log.info("Process started: {}", instance.getId());

        // 清除线程变量
        identityService.setAuthenticatedUserId(null);

        return instance.getId();
    }

    @Override
    @Transactional
    public void completeTask(WorkflowActionReq request) {
        if (request.getComment() != null) {
            taskService.addComment(request.getTaskId(), request.getProcessInstanceId(), request.getComment());
        }
        taskService.complete(request.getTaskId(), request.getVariables());
    }

    @Override
    @Transactional
    public void delegateTask(WorkflowActionReq request) {
        if (request.getComment() != null) {
            taskService.addComment(request.getTaskId(), request.getProcessInstanceId(), "转办: " + request.getComment());
        }
        taskService.delegateTask(request.getTaskId(), request.getAssignee());
    }

    @Override
    @Transactional
    public void rejectTask(WorkflowActionReq request) {
        String taskId = request.getTaskId();
        if (taskId == null) {
            throw new IllegalArgumentException("Task ID cannot be null");
        }

        Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
        if (task == null) {
            throw new RuntimeException("任务不存在: " + taskId);
        }

        String processInstanceId = task.getProcessInstanceId();

        // 添加审批意见
        if (request.getComment() != null) {
            taskService.addComment(taskId, processInstanceId, "驳回: " + request.getComment());
        }

        String targetActivityId = request.getTargetActivityId();
        if (targetActivityId == null || targetActivityId.isEmpty()) {
            throw new RuntimeException("必须指定驳回的目标节点ID");
        }

        List<String> executionIds = new ArrayList<>();

        // 0或null: 驳回当前节点, 1: 驳回并行节点
        Integer rejectType = request.getRejectType();
        if (rejectType != null && rejectType == 1) {
            // 获取当前任务的执行实例
            org.flowable.engine.runtime.Execution execution = runtimeService.createExecutionQuery()
                    .executionId(task.getExecutionId())
                    .singleResult();

            if (execution != null) {
                String parentId = execution.getParentId();
                // 获取所有具有相同父级执行实例的子执行实例（并行分支）
                if (parentId != null) {
                    List<org.flowable.engine.runtime.Execution> siblingExecutions = runtimeService
                            .createExecutionQuery()
                            .processInstanceId(processInstanceId)
                            .parentId(parentId)
                            .list();

                    if (siblingExecutions != null && !siblingExecutions.isEmpty()) {
                        executionIds.addAll(siblingExecutions.stream()
                                .map(org.flowable.engine.runtime.Execution::getId)
                                .collect(Collectors.toList()));
                    }
                }
            }
            // 如果没找到兄弟节点或execution为空（防御性），至少要把自己加进去
            if (executionIds.isEmpty()) {
                executionIds.add(task.getExecutionId());
            }
        } else {
            // 只驳回当前节点
            executionIds.add(task.getExecutionId());
        }

        // 执行跳转
        runtimeService.createChangeActivityStateBuilder()
                .processInstanceId(processInstanceId)
                .moveExecutionsToSingleActivityId(executionIds, targetActivityId)
                .changeState();
    }

    @Override
    public List<WorkflowRecordVO> getProcessHistory(String processInstanceId) {
        // 1. 获取所有历史活动记录
        List<HistoricActivityInstance> activities = historyService.createHistoricActivityInstanceQuery()
                .processInstanceId(processInstanceId)
                .activityTypes(Set.of("userTask", "startEvent", "endEvent"))
                .orderByHistoricActivityInstanceStartTime().asc()
                .list();

        // 2. 获取审批意见
        List<org.flowable.engine.task.Comment> comments = taskService.getProcessInstanceComments(processInstanceId);
        Map<String, String> commentMap = comments.stream()
                .collect(Collectors.toMap(
                        c -> c.getTaskId() != null ? c.getTaskId() : "PROCESS_" + c.getProcessInstanceId(),
                        c -> c.getFullMessage(),
                        (v1, v2) -> v1 + " | " + v2));

        // 3. 收集所有用户ID并批量查询
        Set<String> userIds = activities.stream()
                .map(HistoricActivityInstance::getAssignee)
                .filter(id -> id != null && !id.isEmpty())
                .collect(Collectors.toSet());

        // 补充发起人
        HistoricProcessInstance pi = historyService.createHistoricProcessInstanceQuery()
                .processInstanceId(processInstanceId)
                .singleResult();
        if (pi != null && pi.getStartUserId() != null) {
            userIds.add(pi.getStartUserId());
        }

        Map<String, String> realNameMap = userProvider.getUserRealNames(userIds);

        // 4. 组装结果
        return activities.stream().map(act -> {
            WorkflowRecordVO vo = new WorkflowRecordVO();
            vo.setTaskId(act.getTaskId());
            vo.setTaskName(act.getActivityName());
            vo.setActivityId(act.getActivityId());
            vo.setActivityName(act.getActivityName());
            vo.setAssignee(act.getAssignee());
            vo.setStartTime(act.getStartTime());
            vo.setEndTime(act.getEndTime());
            vo.setDurationInMillis(act.getDurationInMillis());
            vo.setDeleteReason(act.getDeleteReason()); // Populate deleteReason

            // 补全用户信息
            if (act.getAssignee() != null) {
                vo.setUsername(userProvider.getUsername(act.getAssignee()));
                vo.setUserRealName(realNameMap.getOrDefault(act.getAssignee(), act.getAssignee()));
            } else if ("startEvent".equals(act.getActivityType()) && pi != null) {
                vo.setAssignee(pi.getStartUserId());
                vo.setUsername(userProvider.getUsername(pi.getStartUserId()));
                vo.setUserRealName(realNameMap.getOrDefault(pi.getStartUserId(), pi.getStartUserId()));
            }

            // 备注
            if (act.getTaskId() != null) {
                vo.setComment(commentMap.get(act.getTaskId()));
            }

            // 状态
            if (act.getEndTime() != null) {
                vo.setStatus("已完成");
            } else {
                vo.setStatus("进行中");
            }

            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public List<WorkflowRecordVO> getApprovalRecords(String processInstanceId) {
        // 1. 获取所有流转记录
        List<WorkflowRecordVO> history = getProcessHistory(processInstanceId);

        // 2. 审核记录逻辑：只显示最后一次有效记录，排除驳回和转办以及非正常完成（如被并行撤销）的记录
        List<WorkflowRecordVO> filtered = new ArrayList<>();

        // 过滤掉驳回、转办以及非正常完成（如由于流程跳转被撤销）的记录
        List<WorkflowRecordVO> cleanHistory = history.stream()
                .filter(r -> r.getActivityId() != null)
                .filter(r -> {
                    // 1. 过滤掉被撤销/由于外部原因删除的记录 (deleteReason 开启则意味着不是正常办结)
                    if (r.getDeleteReason() != null)
                        return false;

                    // 2. 过滤掉显式的驳回、转办记录
                    String comment = r.getComment();
                    if (comment == null)
                        return true;
                    return !comment.startsWith("驳回:") && !comment.startsWith("转办:");
                })
                .collect(Collectors.toList());

        // 按活动ID分组处理重复节点（只保留最后一轮的记录）
        Map<String, List<WorkflowRecordVO>> grouped = cleanHistory.stream()
                .collect(Collectors.groupingBy(WorkflowRecordVO::getActivityId));

        for (List<WorkflowRecordVO> instances : grouped.values()) {
            if (instances.size() <= 1) {
                filtered.addAll(instances);
                continue;
            }

            // 排序：开始时间升序
            instances.sort((a, b) -> a.getStartTime().compareTo(b.getStartTime()));

            // 找出所有的“最新批次”或“并行批次”
            for (int i = 0; i < instances.size(); i++) {
                WorkflowRecordVO current = instances.get(i);
                boolean superseded = false;

                for (int j = i + 1; j < instances.size(); j++) {
                    WorkflowRecordVO later = instances.get(j);
                    // 如果当前实例完成时间早于后续某个实例的开始时间，说明被覆盖了
                    if (current.getEndTime() != null && !current.getEndTime().after(later.getStartTime())) {
                        superseded = true;
                        break;
                    }
                }

                if (!superseded) {
                    filtered.add(current);
                }
            }
        }

        // 最后按开始时间排序返回
        filtered.sort((a, b) -> a.getStartTime().compareTo(b.getStartTime()));
        return filtered;
    }

    private WorkflowTaskVO convertToVO(Task task) {
        WorkflowTaskVO vo = new WorkflowTaskVO();
        vo.setTaskId(task.getId());
        vo.setTaskName(task.getName());
        vo.setProcessInstanceId(task.getProcessInstanceId());
        vo.setProcessDefinitionId(task.getProcessDefinitionId());
        vo.setAssignee(task.getAssignee());
        vo.setCreateTime(task.getCreateTime());
        return vo;
    }

    private WorkflowTaskVO convertToVO(HistoricTaskInstance task) {
        WorkflowTaskVO vo = new WorkflowTaskVO();
        vo.setTaskId(task.getId());
        vo.setTaskName(task.getName());
        vo.setProcessInstanceId(task.getProcessInstanceId());
        vo.setProcessDefinitionId(task.getProcessDefinitionId());
        vo.setAssignee(task.getAssignee());
        vo.setCreateTime(task.getCreateTime());
        vo.setEndTime(task.getEndTime());
        return vo;
    }
}
