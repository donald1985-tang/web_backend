package com.example.web_backend.workflow.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.Map;

@Data
@Schema(description = "工作流操作请求参数")
public class WorkflowActionReq {
    @Schema(description = "任务ID")
    private String taskId;

    @Schema(description = "流程实例ID")
    private String processInstanceId;

    @Schema(description = "流程定义Key")
    private String processDefinitionKey;

    @Schema(description = "业务主键")
    private String businessKey;

    @Schema(description = "办理人/发起人标识")
    private String assignee;

    @Schema(description = "驳回目标节点ID")
    private String targetActivityId;

    @Schema(description = "驳回类型 (0:当前节点, 1:并行节点)")
    private Integer rejectType;

    @Schema(description = "审批意见/备注")
    private String comment;

    @Schema(description = "流程变量")
    private Map<String, Object> variables;
}
