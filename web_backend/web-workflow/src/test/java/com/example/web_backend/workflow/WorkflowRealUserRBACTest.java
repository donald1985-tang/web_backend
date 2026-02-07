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
public class WorkflowRealUserRBACTest {

    @Autowired
    private IWorkflowService workflowService;

    @BeforeEach
    public void setup() {
        // 使用真实数据库中的用户角色数据
        // 确保数据库中已执行 init-workflow-users.sql 脚本
    }

    @Test
    @Transactional
    public void testRealUserRBACWorkflow() {
        System.out.println("=== 开始真实用户RBAC工作流测试 ===\n");

        // 1. 启动流程（使用普通用户ID 3作为发起人）
        WorkflowActionReq startRequest = new WorkflowActionReq();
        startRequest.setProcessDefinitionKey("rbac-process");
        startRequest.setAssignee("3"); // 使用用户ID
        startRequest.setVariables(new HashMap<>());

        String processInstanceId = workflowService.startProcess(startRequest);
        System.out.println("✅ 流程启动成功，流程实例ID: " + processInstanceId);
        System.out.println("📝 发起人: 用户ID=3 (普通用户)\n");

        // 2. 测试超级管理员（用户ID=1，角色=SUPER_ADMIN）
        System.out.println("=== 测试超级管理员（用户ID=1，角色=SUPER_ADMIN）===");
        List<WorkflowTaskVO> superAdminTasks = workflowService.getTodoTasks("1");
        System.out.println("📋 超级管理员可见任务数量: " + superAdminTasks.size());
        for (WorkflowTaskVO task : superAdminTasks) {
            System.out.println("   - 任务名称: " + task.getTaskName());
        }
        
        assertTrue(superAdminTasks.stream().anyMatch(t -> t.getTaskName().equals("Super Admin Task")), 
                "超级管理员应该能看到Super Admin Task");
        assertFalse(superAdminTasks.stream().anyMatch(t -> t.getTaskName().equals("Admin Task")), 
                "超级管理员不应该能看到Admin Task");
        assertFalse(superAdminTasks.stream().anyMatch(t -> t.getTaskName().equals("User Task")), 
                "超级管理员不应该能看到User Task");
        System.out.println("✅ 超级管理员权限验证通过\n");

        // 3. 测试系统管理员（用户ID=2，角色=ADMIN）
        System.out.println("=== 测试系统管理员（用户ID=2，角色=ADMIN）===");
        List<WorkflowTaskVO> adminTasks = workflowService.getTodoTasks("2");
        System.out.println("📋 系统管理员可见任务数量: " + adminTasks.size());
        for (WorkflowTaskVO task : adminTasks) {
            System.out.println("   - 任务名称: " + task.getTaskName());
        }
        
        assertFalse(adminTasks.stream().anyMatch(t -> t.getTaskName().equals("Super Admin Task")), 
                "系统管理员不应该能看到Super Admin Task");
        assertTrue(adminTasks.stream().anyMatch(t -> t.getTaskName().equals("Admin Task")), 
                "系统管理员应该能看到Admin Task");
        assertFalse(adminTasks.stream().anyMatch(t -> t.getTaskName().equals("User Task")), 
                "系统管理员不应该能看到User Task");
        System.out.println("✅ 系统管理员权限验证通过\n");

        // 4. 测试普通用户（用户ID=3，角色=USER）
        System.out.println("=== 测试普通用户（用户ID=3，角色=USER）===");
        List<WorkflowTaskVO> userTasks = workflowService.getTodoTasks("3");
        System.out.println("📋 普通用户可见任务数量: " + userTasks.size());
        for (WorkflowTaskVO task : userTasks) {
            System.out.println("   - 任务名称: " + task.getTaskName());
        }
        
        assertFalse(userTasks.stream().anyMatch(t -> t.getTaskName().equals("Super Admin Task")), 
                "普通用户不应该能看到Super Admin Task");
        assertFalse(userTasks.stream().anyMatch(t -> t.getTaskName().equals("Admin Task")), 
                "普通用户不应该能看到Admin Task");
        assertTrue(userTasks.stream().anyMatch(t -> t.getTaskName().equals("User Task")), 
                "普通用户应该能看到User Task");
        System.out.println("✅ 普通用户权限验证通过\n");

        // 5. 测试任务完成
        System.out.println("=== 测试任务完成流程 ===");
        
        // 超级管理员完成任务
        if (!superAdminTasks.isEmpty()) {
            WorkflowTaskVO superAdminTask = superAdminTasks.get(0);
            WorkflowActionReq completeRequest = new WorkflowActionReq();
            completeRequest.setTaskId(superAdminTask.getTaskId());
            completeRequest.setProcessInstanceId(processInstanceId);
            completeRequest.setComment("超级管理员审批通过");
            workflowService.completeTask(completeRequest);
            System.out.println("✅ 超级管理员完成任务: " + superAdminTask.getTaskName());
        }

        // 系统管理员完成任务
        if (!adminTasks.isEmpty()) {
            WorkflowTaskVO adminTask = adminTasks.get(0);
            WorkflowActionReq completeRequest = new WorkflowActionReq();
            completeRequest.setTaskId(adminTask.getTaskId());
            completeRequest.setProcessInstanceId(processInstanceId);
            completeRequest.setComment("系统管理员审批通过");
            workflowService.completeTask(completeRequest);
            System.out.println("✅ 系统管理员完成任务: " + adminTask.getTaskName());
        }

        // 普通用户完成任务
        if (!userTasks.isEmpty()) {
            WorkflowTaskVO userTask = userTasks.get(0);
            WorkflowActionReq completeRequest = new WorkflowActionReq();
            completeRequest.setTaskId(userTask.getTaskId());
            completeRequest.setProcessInstanceId(processInstanceId);
            completeRequest.setComment("普通用户完成任务");
            workflowService.completeTask(completeRequest);
            System.out.println("✅ 普通用户完成任务: " + userTask.getTaskName());
        }

        // 6. 验证所有任务已完成
        List<WorkflowTaskVO> remainingTasks = workflowService.getTodoTasks("1");
        remainingTasks.addAll(workflowService.getTodoTasks("2"));
        remainingTasks.addAll(workflowService.getTodoTasks("3"));
        
        assertTrue(remainingTasks.isEmpty(), "所有任务应该已完成");
        System.out.println("✅ 所有任务已完成，流程结束\n");

        // 7. 查看已完成的任务
        System.out.println("=== 查看已完成任务 ===");
        for (String userId : new String[]{"1", "2", "3"}) {
            List<WorkflowTaskVO> doneTasks = workflowService.getDoneTasks(userId);
            System.out.println("用户ID=" + userId + " 已完成任务数量: " + doneTasks.size());
            for (WorkflowTaskVO task : doneTasks) {
                System.out.println("   - 任务名称: " + task.getTaskName() + 
                                   ", 完成时间: " + task.getEndTime());
            }
        }

        System.out.println("\n=== 真实用户RBAC工作流测试完成 ===");
    }

    @Test
    @Transactional
    public void testUserPermissionIsolation() {
        System.out.println("=== 测试用户权限隔离 ===\n");

        // 启动流程
        WorkflowActionReq startRequest = new WorkflowActionReq();
        startRequest.setProcessDefinitionKey("rbac-process");
        startRequest.setAssignee("3");
        startRequest.setVariables(new HashMap<>());

        String processInstanceId = workflowService.startProcess(startRequest);
        System.out.println("✅ 流程启动成功\n");

        // 验证每个用户只能看到自己的任务
        for (int userId = 1; userId <= 3; userId++) {
            List<WorkflowTaskVO> tasks = workflowService.getTodoTasks(String.valueOf(userId));
            System.out.println("用户ID=" + userId + " 可见任务:");
            
            for (WorkflowTaskVO task : tasks) {
                System.out.println("   - " + task.getTaskName());
                
                // 验证任务是否属于该用户的角色
                String expectedTaskName = getExpectedTaskName(userId);
                assertEquals(expectedTaskName, task.getTaskName(), 
                        "用户ID=" + userId + " 只能看到 " + expectedTaskName);
            }
            
            assertEquals(1, tasks.size(), "用户ID=" + userId + " 应该只能看到1个任务");
        }

        System.out.println("\n✅ 用户权限隔离测试通过");
    }

    private String getExpectedTaskName(int userId) {
        switch (userId) {
            case 1:
                return "Super Admin Task";
            case 2:
                return "Admin Task";
            case 3:
                return "User Task";
            default:
                throw new IllegalArgumentException("Invalid user ID: " + userId);
        }
    }
}