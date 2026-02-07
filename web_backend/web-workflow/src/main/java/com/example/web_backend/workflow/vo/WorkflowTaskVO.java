package com.example.web_backend.workflow.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.Date;

@Data
@Schema(description = "工作流任务展示对象")
public class WorkflowTaskVO {
    @Schema(description = "任务ID")
    private String taskId;

    @Schema(description = "任务名称")
    private String taskName;

    @Schema(description = "流程实例ID")
    private String processInstanceId;

    @Schema(description = "流程定义ID")
    private String processDefinitionId;

    @Schema(description = "当前办理人/认领人")
    private String assignee;

    @Schema(description = "业务主键")
    private String businessKey;

    @Schema(description = "任务创建时间")
    private Date createTime;

    @Schema(description = "任务结束时间")
    private Date endTime;
}
