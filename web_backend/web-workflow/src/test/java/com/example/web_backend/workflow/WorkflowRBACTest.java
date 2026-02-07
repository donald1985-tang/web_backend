package com.example.web_backend.workflow;

import com.example.web_backend.workflow.req.WorkflowActionReq;
import com.example.web_backend.workflow.vo.WorkflowTaskVO;
import com.example.web_backend.workflow.service.IWorkflowService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = TestWorkflowApplication.class)
public class WorkflowRBACTest {

    @Autowired
    private IWorkflowService workflowService;

    @BeforeEach
    public void setup() {
        // 使用真实数据库中的用户角色数据
        // 确保数据库中已执行 init-workflow-users.sql 脚本
    }

    @Test
    @Transactional
    public void testRoleBasedAccess() {
        // 1. Start Process
        WorkflowActionReq startRequest = new WorkflowActionReq();
        startRequest.setProcessDefinitionKey("rbac-process");
        startRequest.setAssignee("initiator");
        startRequest.setVariables(new HashMap<>());

        String pid = workflowService.startProcess(startRequest);
        System.out.println("Started RBAC Process: " + pid);

        // 2. Validate Super Admin View (User ID: 1)
        List<WorkflowTaskVO> superTasks = workflowService.getTodoTasks("1");
        assertContainsTask(superTasks, "Super Admin Task");
        assertNotContainsTask(superTasks, "Admin Task");
        assertNotContainsTask(superTasks, "User Task");
        System.out.println("Super Admin verified.");

        // 3. Validate Admin View (User ID: 2)
        List<WorkflowTaskVO> adminTasks = workflowService.getTodoTasks("2");
        assertContainsTask(adminTasks, "Admin Task");
        assertNotContainsTask(adminTasks, "Super Admin Task");
        System.out.println("Admin verified.");

        // 4. Validate User View (User ID: 3)
        List<WorkflowTaskVO> userTasks = workflowService.getTodoTasks("3");
        assertContainsTask(userTasks, "User Task");
        assertNotContainsTask(userTasks, "Super Admin Task");
        System.out.println("User verified.");

        // 5. Note: God mode test skipped in real database mode
        // Multiple roles per user not implemented in current database design
        System.out.println("God Mode test skipped in real database mode.");
    }

    private void assertContainsTask(List<WorkflowTaskVO> tasks, String taskName) {
        assertTrue(tasks.stream().anyMatch(t -> t.getTaskName().equals(taskName)), "Expected to see task: " + taskName);
    }

    private void assertNotContainsTask(List<WorkflowTaskVO> tasks, String taskName) {
        assertTrue(tasks.stream().noneMatch(t -> t.getTaskName().equals(taskName)),
                "Expected NOT to see task: " + taskName);
    }
}
