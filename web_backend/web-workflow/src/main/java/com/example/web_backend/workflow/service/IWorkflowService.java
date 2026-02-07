package com.example.web_backend.workflow.service;

import com.example.web_backend.workflow.req.WorkflowActionReq;
import com.example.web_backend.workflow.vo.WorkflowRecordVO;
import com.example.web_backend.workflow.vo.WorkflowTaskVO;

import java.util.List;

public interface IWorkflowService {

    // 查询待办 (自动关联用户角色)
    List<WorkflowTaskVO> getTodoTasks(String userId);

    // 查询已办
    List<WorkflowTaskVO> getDoneTasks(String userId);

    // 查询发起
    List<WorkflowTaskVO> getMyStartedProcesses(String userId);

    // 任务发起
    String startProcess(WorkflowActionReq request);

    // 任务处理
    void completeTask(WorkflowActionReq request);

    // 任务转发
    void delegateTask(WorkflowActionReq request);

    // 任务退回
    void rejectTask(WorkflowActionReq request);

    // 获取流程轨迹记录 (流转过程)
    List<WorkflowRecordVO> getProcessHistory(String processInstanceId);

    // 获取审核记录 (节点汇总)
    List<WorkflowRecordVO> getApprovalRecords(String processInstanceId);
}
