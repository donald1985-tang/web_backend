package com.example.web_backend.workflow;

import com.example.web_backend.workflow.vo.WorkflowTaskVO;
import com.example.web_backend.workflow.req.WorkflowActionReq;
import com.example.web_backend.workflow.service.IWorkflowService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import com.example.web_backend.system.WebBaseBackendApplication;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = WebBaseBackendApplication.class)
@ActiveProfiles("test")
public class WorkflowParallelApprovalTest {

    @Autowired
    private IWorkflowService workflowService;

    @BeforeEach
    public void setup() {
        // 确保数据库中已执行初始化脚本
        System.out.println("=== 开始测试并行审批流程 ===");
    }

    @Test
    public void testParallelApprovalProcess() {
        // 1. 启动流程
        WorkflowActionReq startRequest = new WorkflowActionReq();
        startRequest.setProcessDefinitionKey("parallelApprovalProcess");
        startRequest.setVariables(Map.of(
                "submitAction", "submit"
        ));
        String processInstanceId = workflowService.startProcess(startRequest);
        assertNotNull(processInstanceId, "流程启动失败");
        System.out.println("✅ 流程启动成功: " + processInstanceId);

        // 2. 普通用户(3)查看待办任务 - 提交申请
        List<WorkflowTaskVO> userTasks = workflowService.getTodoTasks("3");
        assertTrue(!userTasks.isEmpty(), "普通用户无待办任务");
        System.out.println("✅ 普通用户待办任务数: " + userTasks.size());

        // 3. 普通用户(3)完成提交申请任务
        String submitTaskId = userTasks.stream()
                .filter(task -> "提交申请".equals(task.getTaskName()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("未找到提交申请任务"))
                .getTaskId();
        WorkflowActionReq submitRequest = new WorkflowActionReq();
        submitRequest.setTaskId(submitTaskId);
        submitRequest.setVariables(Map.of(
                "submitAction", "submit"
        ));
        workflowService.completeTask(submitRequest);
        System.out.println("✅ 普通用户完成提交申请任务");

        // 4. 并行审批：部门经理(2)和财务(1)查看待办任务
        List<WorkflowTaskVO> managerTasks = workflowService.getTodoTasks("2");
        List<WorkflowTaskVO> financeTasks = workflowService.getTodoTasks("1");
        assertTrue(!managerTasks.isEmpty(), "部门经理无待办任务");
        assertTrue(!financeTasks.isEmpty(), "财务无待办任务");
        System.out.println("✅ 部门经理待办任务数: " + managerTasks.size());
        System.out.println("✅ 财务待办任务数: " + financeTasks.size());

        // 5. 部门经理(2)审批通过
        String managerTaskId = managerTasks.stream()
                .filter(task -> "部门经理审批".equals(task.getTaskName()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("未找到部门经理审批任务"))
                .getTaskId();
        WorkflowActionReq managerRequest = new WorkflowActionReq();
        managerRequest.setTaskId(managerTaskId);
        managerRequest.setVariables(Map.of(
                "managerApproval", "approve"
        ));
        workflowService.completeTask(managerRequest);
        System.out.println("✅ 部门经理审批通过");

        // 6. 财务(1)审批通过
        String financeTaskId = financeTasks.stream()
                .filter(task -> "财务审批".equals(task.getTaskName()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("未找到财务审批任务"))
                .getTaskId();
        WorkflowActionReq financeRequest = new WorkflowActionReq();
        financeRequest.setTaskId(financeTaskId);
        financeRequest.setVariables(Map.of(
                "financeApproval", "approve"
        ));
        workflowService.completeTask(financeRequest);
        System.out.println("✅ 财务审批通过");

        // 7. 验证流程结束（通过检查待办任务是否为空）
        List<WorkflowTaskVO> endTasks = workflowService.getTodoTasks("3");
        List<WorkflowTaskVO> endManagerTasks = workflowService.getTodoTasks("2");
        List<WorkflowTaskVO> endFinanceTasks = workflowService.getTodoTasks("1");
        assertTrue(endTasks.isEmpty(), "普通用户仍有待办任务");
        assertTrue(endManagerTasks.isEmpty(), "部门经理仍有待办任务");
        assertTrue(endFinanceTasks.isEmpty(), "财务仍有待办任务");
        System.out.println("✅ 流程正常结束");
    }

    @Test
    public void testParallelApprovalWithRejection() {
        // 1. 启动流程
        WorkflowActionReq startRequest = new WorkflowActionReq();
        startRequest.setProcessDefinitionKey("parallelApprovalProcess");
        startRequest.setVariables(Map.of(
                "submitAction", "submit"
        ));
        String processInstanceId = workflowService.startProcess(startRequest);
        assertNotNull(processInstanceId, "流程启动失败");
        System.out.println("\n=== 开始测试驳回功能 ===");
        System.out.println("✅ 流程启动成功: " + processInstanceId);

        // 2. 普通用户(3)完成提交申请任务
        List<WorkflowTaskVO> userTasks = workflowService.getTodoTasks("3");
        String submitTaskId = userTasks.stream()
                .filter(task -> "提交申请".equals(task.getTaskName()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("未找到提交申请任务"))
                .getTaskId();
        WorkflowActionReq submitRequest = new WorkflowActionReq();
        submitRequest.setTaskId(submitTaskId);
        submitRequest.setVariables(Map.of(
                "submitAction", "submit"
        ));
        workflowService.completeTask(submitRequest);
        System.out.println("✅ 普通用户完成提交申请任务");

        // 3. 并行审批：部门经理(2)和财务(1)查看待办任务
        List<WorkflowTaskVO> managerTasks = workflowService.getTodoTasks("2");
        List<WorkflowTaskVO> financeTasks = workflowService.getTodoTasks("1");

        // 4. 部门经理(2)审批通过
        String managerTaskId = managerTasks.stream()
                .filter(task -> "部门经理审批".equals(task.getTaskName()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("未找到部门经理审批任务"))
                .getTaskId();
        WorkflowActionReq managerRequest = new WorkflowActionReq();
        managerRequest.setTaskId(managerTaskId);
        managerRequest.setVariables(Map.of(
                "managerApproval", "approve"
        ));
        workflowService.completeTask(managerRequest);
        System.out.println("✅ 部门经理审批通过");

        // 5. 财务(1)审批驳回
        String financeTaskId = financeTasks.stream()
                .filter(task -> "财务审批".equals(task.getTaskName()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("未找到财务审批任务"))
                .getTaskId();
        WorkflowActionReq financeRequest = new WorkflowActionReq();
        financeRequest.setTaskId(financeTaskId);
        financeRequest.setVariables(Map.of(
                "financeApproval", "reject"
        ));
        workflowService.completeTask(financeRequest);
        System.out.println("✅ 财务审批驳回");

        // 6. 普通用户(3)查看驳回修改任务
        userTasks = workflowService.getTodoTasks("3");
        assertTrue(!userTasks.isEmpty(), "普通用户无驳回修改任务");
        System.out.println("✅ 普通用户待办任务数(驳回修改): " + userTasks.size());

        // 7. 普通用户(3)完成驳回修改任务
        String rejectTaskId = userTasks.stream()
                .filter(task -> "驳回修改".equals(task.getTaskName()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("未找到驳回修改任务"))
                .getTaskId();
        WorkflowActionReq rejectRequest = new WorkflowActionReq();
        rejectRequest.setTaskId(rejectTaskId);
        rejectRequest.setVariables(Map.of());
        workflowService.completeTask(rejectRequest);
        System.out.println("✅ 普通用户完成驳回修改任务");

        // 8. 验证流程回到提交申请环节
        userTasks = workflowService.getTodoTasks("3");
        assertTrue(!userTasks.isEmpty(), "普通用户无提交申请任务");
        System.out.println("✅ 流程成功回到提交申请环节");
    }

    @Test
    public void testParallelApprovalWithAllRejection() {
        // 1. 启动流程
        WorkflowActionReq startRequest = new WorkflowActionReq();
        startRequest.setProcessDefinitionKey("parallelApprovalProcess");
        startRequest.setVariables(Map.of(
                "submitAction", "submit"
        ));
        String processInstanceId = workflowService.startProcess(startRequest);
        assertNotNull(processInstanceId, "流程启动失败");
        System.out.println("\n=== 开始测试全部驳回功能 ===");
        System.out.println("✅ 流程启动成功: " + processInstanceId);

        // 2. 普通用户(3)完成提交申请任务
        List<WorkflowTaskVO> userTasks = workflowService.getTodoTasks("3");
        String submitTaskId = userTasks.stream()
                .filter(task -> "提交申请".equals(task.getTaskName()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("未找到提交申请任务"))
                .getTaskId();
        WorkflowActionReq submitRequest = new WorkflowActionReq();
        submitRequest.setTaskId(submitTaskId);
        submitRequest.setVariables(Map.of(
                "submitAction", "submit"
        ));
        workflowService.completeTask(submitRequest);
        System.out.println("✅ 普通用户完成提交申请任务");

        // 3. 并行审批：部门经理(2)和财务(1)查看待办任务
        List<WorkflowTaskVO> managerTasks = workflowService.getTodoTasks("2");
        List<WorkflowTaskVO> financeTasks = workflowService.getTodoTasks("1");

        // 4. 部门经理(2)审批驳回
        String managerTaskId = managerTasks.stream()
                .filter(task -> "部门经理审批".equals(task.getTaskName()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("未找到部门经理审批任务"))
                .getTaskId();
        WorkflowActionReq managerRequest = new WorkflowActionReq();
        managerRequest.setTaskId(managerTaskId);
        managerRequest.setVariables(Map.of(
                "managerApproval", "reject"
        ));
        workflowService.completeTask(managerRequest);
        System.out.println("✅ 部门经理审批驳回");

        // 5. 财务(1)审批驳回
        String financeTaskId = financeTasks.stream()
                .filter(task -> "财务审批".equals(task.getTaskName()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("未找到财务审批任务"))
                .getTaskId();
        WorkflowActionReq financeRequest = new WorkflowActionReq();
        financeRequest.setTaskId(financeTaskId);
        financeRequest.setVariables(Map.of(
                "financeApproval", "reject"
        ));
        workflowService.completeTask(financeRequest);
        System.out.println("✅ 财务审批驳回");

        // 6. 普通用户(3)查看驳回修改任务
        userTasks = workflowService.getTodoTasks("3");
        assertTrue(!userTasks.isEmpty(), "普通用户无驳回修改任务");
        System.out.println("✅ 普通用户待办任务数(驳回修改): " + userTasks.size());

        // 7. 普通用户(3)完成驳回修改任务
        String rejectTaskId = userTasks.stream()
                .filter(task -> "驳回修改".equals(task.getTaskName()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("未找到驳回修改任务"))
                .getTaskId();
        WorkflowActionReq rejectRequest = new WorkflowActionReq();
        rejectRequest.setTaskId(rejectTaskId);
        rejectRequest.setVariables(Map.of());
        workflowService.completeTask(rejectRequest);
        System.out.println("✅ 普通用户完成驳回修改任务");

        // 8. 验证流程回到提交申请环节
        userTasks = workflowService.getTodoTasks("3");
        assertTrue(!userTasks.isEmpty(), "普通用户无提交申请任务");
        System.out.println("✅ 流程成功回到提交申请环节");
    }
}
