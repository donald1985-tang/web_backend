package com.example.web_backend.workflow.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.Date;

@Data
@Schema(description = "工作流轨迹记录展示对象")
public class WorkflowRecordVO {
    @Schema(description = "任务ID")
    private String taskId;

    @Schema(description = "任务/活动名称")
    private String taskName;

    @Schema(description = "节点定义ID")
    private String activityId;

    @Schema(description = "节点定义名称")
    private String activityName;

    @Schema(description = "办理人ID")
    private String assignee;

    @Schema(description = "用户账号")
    private String username;

    @Schema(description = "用户实名")
    private String userRealName;

    @Schema(description = "到达时间")
    private Date startTime;

    @Schema(description = "办理时间")
    private Date endTime;

    @Schema(description = "办理时长(毫秒)")
    private Long durationInMillis;

    @Schema(description = "审批意见")
    private String comment;

    @Schema(description = "节点状态 (已完成/进行中)")
    private String status;

    @Schema(description = "删除原因 (通常表示非正常完成，如被撤回或驳回)")
    private String deleteReason;
}
