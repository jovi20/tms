package com.ruoyi.chengyun.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 报销申请流程记录对象 cy_reimb_process_log
 * 
 * @author ruoyi
 * @date 2026-04-28
 */
public class CyReimbProcessLog extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private String id;

    /** 报销申请ID */
    private String applicationId;

    /** 申请单号 */
    private String applicationNo;

    /** 流程类型：submit-提交，approveB-业务员审批，approveC-客户审批，rejectB-业务员拒绝，rejectC-客户拒绝，cancel-取消，finish-完成 */
    private String processType;

    /** 变更前状态 */
    private String fromStatus;

    /** 变更后状态 */
    private String toStatus;

    /** 操作人ID */
    private String operatorId;

    /** 操作人姓名 */
    private String operatorName;

    /** 操作人角色：employee-员工，business-业务员，customer-客户 */
    private String operatorRole;

    /** 操作时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date operateTime;

    /** 备注/审批意见 */
    private String remark;

    public void setId(String id) 
    {
        this.id = id;
    }

    public String getId() 
    {
        return id;
    }

    public void setApplicationId(String applicationId) 
    {
        this.applicationId = applicationId;
    }

    public String getApplicationId() 
    {
        return applicationId;
    }

    public void setApplicationNo(String applicationNo) 
    {
        this.applicationNo = applicationNo;
    }

    public String getApplicationNo() 
    {
        return applicationNo;
    }

    public void setProcessType(String processType) 
    {
        this.processType = processType;
    }

    public String getProcessType() 
    {
        return processType;
    }

    public void setFromStatus(String fromStatus) 
    {
        this.fromStatus = fromStatus;
    }

    public String getFromStatus() 
    {
        return fromStatus;
    }

    public void setToStatus(String toStatus) 
    {
        this.toStatus = toStatus;
    }

    public String getToStatus() 
    {
        return toStatus;
    }

    public void setOperatorId(String operatorId) 
    {
        this.operatorId = operatorId;
    }

    public String getOperatorId() 
    {
        return operatorId;
    }

    public void setOperatorName(String operatorName) 
    {
        this.operatorName = operatorName;
    }

    public String getOperatorName() 
    {
        return operatorName;
    }

    public void setOperatorRole(String operatorRole) 
    {
        this.operatorRole = operatorRole;
    }

    public String getOperatorRole() 
    {
        return operatorRole;
    }

    public void setOperateTime(Date operateTime) 
    {
        this.operateTime = operateTime;
    }

    public Date getOperateTime() 
    {
        return operateTime;
    }

    public void setRemark(String remark) 
    {
        this.remark = remark;
    }

    public String getRemark() 
    {
        return remark;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("applicationId", getApplicationId())
            .append("applicationNo", getApplicationNo())
            .append("processType", getProcessType())
            .append("fromStatus", getFromStatus())
            .append("toStatus", getToStatus())
            .append("operatorId", getOperatorId())
            .append("operatorName", getOperatorName())
            .append("operatorRole", getOperatorRole())
            .append("operateTime", getOperateTime())
            .append("remark", getRemark())
            .append("createTime", getCreateTime())
            .toString();
    }
}
