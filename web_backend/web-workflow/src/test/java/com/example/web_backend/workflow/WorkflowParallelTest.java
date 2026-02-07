package com.example.web_backend.workflow;

import com.example.web_backend.workflow.req.WorkflowActionReq;
import com.example.web_backend.workflow.service.IWorkflowService;

import org.flowable.engine.TaskService;
import org.flowable.task.api.Task;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(classes = TestWorkflowApplication.class)
public class WorkflowParallelTest {

    @Autowired
    private IWorkflowService workflowService;

    @Autowired
    private TaskService taskService;

    @Test
    @Transactional
    public void testParallelReject() {
        // 1. Start Process
        String userId = "user1";
        WorkflowActionReq startRequest = new WorkflowActionReq();
        startRequest.setProcessDefinitionKey("parallel-process");
        startRequest.setAssignee(userId);
        startRequest.setBusinessKey("BIZ-001");
        // Explicitly set assignee variable
        HashMap<String, Object> vars = new HashMap<>();
        vars.put("assignee", userId);
        startRequest.setVariables(vars);

        String processInstanceId = workflowService.startProcess(startRequest);
        assertNotNull(processInstanceId);

        // 2. Complete Task A
        Task taskA = taskService.createTaskQuery().processInstanceId(processInstanceId).singleResult();
        assertEquals("Task A", taskA.getName());

        WorkflowActionReq completeRequestA = new WorkflowActionReq();
        completeRequestA.setTaskId(taskA.getId());
        completeRequestA.setVariables(new HashMap<>());
        workflowService.completeTask(completeRequestA);

        // 3. Verify Parallel Tasks B1 and B2 exist
        List<Task> tasks = taskService.createTaskQuery().processInstanceId(processInstanceId).list();
        assertEquals(2, tasks.size());

        // Find Task B1
        Task taskB1 = tasks.stream().filter(t -> "Task B1".equals(t.getName())).findFirst().orElse(null);
        assertNotNull(taskB1);

        // 4. Reject Task B1 to Task A with rejectType = 1 (Parallel Reject)
        WorkflowActionReq rejectRequest = new WorkflowActionReq();
        rejectRequest.setTaskId(taskB1.getId());
        rejectRequest.setProcessInstanceId(processInstanceId);
        rejectRequest.setTargetActivityId("taskA");
        rejectRequest.setComment("Rejecting to start");
        rejectRequest.setRejectType(1); // Parallel reject

        workflowService.rejectTask(rejectRequest);

        // 5. Verify that we are back at Task A (1 task only)
        tasks = taskService.createTaskQuery().processInstanceId(processInstanceId).list();
        assertEquals(1, tasks.size());
        assertEquals("Task A", tasks.get(0).getName());

        System.out.println("Parallel rejection test passed!");
    }
}
