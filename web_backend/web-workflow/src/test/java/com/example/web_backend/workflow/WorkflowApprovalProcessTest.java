package com.example.web_backend.workflow;

import com.example.web_backend.workflow.req.WorkflowActionReq;
import com.example.web_backend.workflow.vo.WorkflowTaskVO;
import com.example.web_backend.workflow.service.IWorkflowService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = TestWorkflowApplication.class)
public class WorkflowApprovalProcessTest {

    @Autowired
    private IWorkflowService workflowService;

    @BeforeEach
    public void setup() {
        // 使用真实数据库中的用户角色数据
        // 确保数据库中已执行 init-workflow-users.sql 脚本
    }

    @Test
    @Transactional
    public void testApprovalProcess() {
        System.out.println("=== 开始多级审批流程测试 ===\n");

        // 1. 启动审批流程（使用普通用户ID 3作为发起人）
        WorkflowActionReq startRequest = new WorkflowActionReq();
        startRequest.setProcessDefinitionKey("approval-process");
        startRequest.setAssignee("3"); // 普通用户发起
        startRequest.setVariables(new HashMap<>());

        String processInstanceId = workflowService.startProcess(startRequest);
        System.out.println("✅ 审批流程启动成功，流程实例ID: " + processInstanceId);
        System.out.println("📝 发起人: 用户ID=3 (普通用户)\n");

        // 2. 第一阶段：普通用户提交申请
        System.out.println("=== 第一阶段：普通用户提交申请 ===");
        List<WorkflowTaskVO> userTasks = workflowService.getTodoTasks("3");
        assertEquals(1, userTasks.size(), "普通用户应该有1个待办任务");
        assertEquals("用户提交申请", userTasks.get(0).getTaskName(), "任务名称应该是'用户提交申请'");
        
        System.out.println("📋 普通用户待办任务: " + userTasks.get(0).getTaskName());
        
        // 普通用户完成任务
        WorkflowActionReq userCompleteRequest = new WorkflowActionReq();
        userCompleteRequest.setTaskId(userTasks.get(0).getTaskId());
        userCompleteRequest.setProcessInstanceId(processInstanceId);
        userCompleteRequest.setComment("提交审批申请");
        workflowService.completeTask(userCompleteRequest);
        System.out.println("✅ 普通用户提交申请完成\n");

        // 3. 第二阶段：系统管理员审批
        System.out.println("=== 第二阶段：系统管理员审批 ===");
        List<WorkflowTaskVO> adminTasks = workflowService.getTodoTasks("2");
        assertEquals(1, adminTasks.size(), "系统管理员应该有1个待办任务");
        assertEquals("管理员审批", adminTasks.get(0).getTaskName(), "任务名称应该是'管理员审批'");
        
        System.out.println("📋 系统管理员待办任务: " + adminTasks.get(0).getTaskName());
        
        // 验证其他用户看不到这个任务
        List<WorkflowTaskVO> superAdminTasks = workflowService.getTodoTasks("1");
        List<WorkflowTaskVO> userTasksAfterSubmit = workflowService.getTodoTasks("3");
        assertTrue(superAdminTasks.isEmpty(), "超级管理员不应该能看到管理员的审批任务");
        assertTrue(userTasksAfterSubmit.isEmpty(), "普通用户提交后不应该能看到管理员的审批任务");
        
        // 系统管理员完成任务
        WorkflowActionReq adminCompleteRequest = new WorkflowActionReq();
        adminCompleteRequest.setTaskId(adminTasks.get(0).getTaskId());
        adminCompleteRequest.setProcessInstanceId(processInstanceId);
        adminCompleteRequest.setComment("管理员审批通过");
        workflowService.completeTask(adminCompleteRequest);
        System.out.println("✅ 系统管理员审批完成\n");

        // 4. 第三阶段：超级管理员最终审批
        System.out.println("=== 第三阶段：超级管理员最终审批 ===");
        List<WorkflowTaskVO> superAdminTasksFinal = workflowService.getTodoTasks("1");
        assertEquals(1, superAdminTasksFinal.size(), "超级管理员应该有1个待办任务");
        assertEquals("超级管理员最终审批", superAdminTasksFinal.get(0).getTaskName(), "任务名称应该是'超级管理员最终审批'");
        
        System.out.println("📋 超级管理员待办任务: " + superAdminTasksFinal.get(0).getTaskName());
        
        // 验证其他用户看不到这个任务
        List<WorkflowTaskVO> adminTasksAfterApproval = workflowService.getTodoTasks("2");
        List<WorkflowTaskVO> userTasksAfterApproval = workflowService.getTodoTasks("3");
        assertTrue(adminTasksAfterApproval.isEmpty(), "系统管理员不应该能看到超级管理员的审批任务");
        assertTrue(userTasksAfterApproval.isEmpty(), "普通用户不应该能看到超级管理员的审批任务");
        
        // 超级管理员完成任务
        WorkflowActionReq superAdminCompleteRequest = new WorkflowActionReq();
        superAdminCompleteRequest.setTaskId(superAdminTasksFinal.get(0).getTaskId());
        superAdminCompleteRequest.setProcessInstanceId(processInstanceId);
        superAdminCompleteRequest.setComment("超级管理员最终审批通过");
        workflowService.completeTask(superAdminCompleteRequest);
        System.out.println("✅ 超级管理员最终审批完成\n");

        // 5. 验证流程结束
        System.out.println("=== 验证流程结束 ===");
        List<WorkflowTaskVO> allRemainingTasks = new java.util.ArrayList<>();
        allRemainingTasks.addAll(workflowService.getTodoTasks("1"));
        allRemainingTasks.addAll(workflowService.getTodoTasks("2"));
        allRemainingTasks.addAll(workflowService.getTodoTasks("3"));
        
        assertTrue(allRemainingTasks.isEmpty(), "所有任务应该已完成，流程应该结束");
        System.out.println("✅ 所有任务已完成，流程成功结束\n");

        // 6. 查看所有用户的已完成任务
        System.out.println("=== 查看所有用户的已完成任务 ===");
        String[] users = {"1", "2", "3"};
        String[] userNames = {"超级管理员", "系统管理员", "普通用户"};
        
        for (int i = 0; i < users.length; i++) {
            List<WorkflowTaskVO> doneTasks = workflowService.getDoneTasks(users[i]);
            System.out.println(userNames[i] + " (用户ID=" + users[i] + ") 已完成任务:");
            
            for (WorkflowTaskVO task : doneTasks) {
                System.out.println("   - 任务名称: " + task.getTaskName());
                System.out.println("     流程实例ID: " + task.getProcessInstanceId());
                System.out.println("     完成时间: " + task.getEndTime());
            }
        }

        System.out.println("\n=== 多级审批流程测试完成 ===");
    }

    @Test
    @Transactional
    public void testTaskVisibilityDuringProcess() {
        System.out.println("=== 测试流程进行中的任务可见性 ===\n");

        // 启动流程
        WorkflowActionReq startRequest = new WorkflowActionReq();
        startRequest.setProcessDefinitionKey("approval-process");
        startRequest.setAssignee("3");
        startRequest.setVariables(new HashMap<>());

        String processInstanceId = workflowService.startProcess(startRequest);
        System.out.println("✅ 流程启动成功\n");

        // 阶段1：只有普通用户能看到任务
        System.out.println("=== 阶段1：普通用户提交申请 ===");
        List<WorkflowTaskVO> userTasks = workflowService.getTodoTasks("3");
        List<WorkflowTaskVO> adminTasks = workflowService.getTodoTasks("2");
        List<WorkflowTaskVO> superAdminTasks = workflowService.getTodoTasks("1");
        
        assertEquals(1, userTasks.size(), "普通用户应该有1个任务");
        assertTrue(adminTasks.isEmpty(), "系统管理员不应该有任务");
        assertTrue(superAdminTasks.isEmpty(), "超级管理员不应该有任务");
        System.out.println("✅ 只有普通用户能看到任务\n");

        // 普通用户完成任务
        WorkflowActionReq userCompleteRequest = new WorkflowActionReq();
        userCompleteRequest.setTaskId(userTasks.get(0).getTaskId());
        userCompleteRequest.setProcessInstanceId(processInstanceId);
        workflowService.completeTask(userCompleteRequest);

        // 阶段2：只有系统管理员能看到任务
        System.out.println("=== 阶段2：系统管理员审批 ===");
        userTasks = workflowService.getTodoTasks("3");
        adminTasks = workflowService.getTodoTasks("2");
        superAdminTasks = workflowService.getTodoTasks("1");
        
        assertTrue(userTasks.isEmpty(), "普通用户不应该有任务");
        assertEquals(1, adminTasks.size(), "系统管理员应该有1个任务");
        assertTrue(superAdminTasks.isEmpty(), "超级管理员不应该有任务");
        System.out.println("✅ 只有系统管理员能看到任务\n");

        // 系统管理员完成任务
        WorkflowActionReq adminCompleteRequest = new WorkflowActionReq();
        adminCompleteRequest.setTaskId(adminTasks.get(0).getTaskId());
        adminCompleteRequest.setProcessInstanceId(processInstanceId);
        workflowService.completeTask(adminCompleteRequest);

        // 阶段3：只有超级管理员能看到任务
        System.out.println("=== 阶段3：超级管理员最终审批 ===");
        userTasks = workflowService.getTodoTasks("3");
        adminTasks = workflowService.getTodoTasks("2");
        superAdminTasks = workflowService.getTodoTasks("1");
        
        assertTrue(userTasks.isEmpty(), "普通用户不应该有任务");
        assertTrue(adminTasks.isEmpty(), "系统管理员不应该有任务");
        assertEquals(1, superAdminTasks.size(), "超级管理员应该有1个任务");
        System.out.println("✅ 只有超级管理员能看到任务\n");

        // 超级管理员完成任务
        WorkflowActionReq superAdminCompleteRequest = new WorkflowActionReq();
        superAdminCompleteRequest.setTaskId(superAdminTasks.get(0).getTaskId());
        superAdminCompleteRequest.setProcessInstanceId(processInstanceId);
        workflowService.completeTask(superAdminCompleteRequest);

        // 阶段4：所有任务完成
        System.out.println("=== 阶段4：流程结束 ===");
        userTasks = workflowService.getTodoTasks("3");
        adminTasks = workflowService.getTodoTasks("2");
        superAdminTasks = workflowService.getTodoTasks("1");
        
        assertTrue(userTasks.isEmpty(), "普通用户不应该有任务");
        assertTrue(adminTasks.isEmpty(), "系统管理员不应该有任务");
        assertTrue(superAdminTasks.isEmpty(), "超级管理员不应该有任务");
        System.out.println("✅ 所有任务已完成，流程结束\n");

        System.out.println("=== 任务可见性测试通过 ===");
    }
}