package com.ruoyi.chengyun.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 批次结算单操作日志对象 t_batch_settlement_log
 */
public class BatchSettlementLog extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private String id;
    private String settlementId;
    private String settlementNo;
    private String actionType;
    private String fromStatus;
    private String toStatus;
    private String operatorId;
    private String operatorName;
    private String operatorRole;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public String getSettlementId()
    {
        return settlementId;
    }

    public void setSettlementId(String settlementId)
    {
        this.settlementId = settlementId;
    }

    public String getSettlementNo()
    {
        return settlementNo;
    }

    public void setSettlementNo(String settlementNo)
    {
        this.settlementNo = settlementNo;
    }

    public String getActionType()
    {
        return actionType;
    }

    public void setActionType(String actionType)
    {
        this.actionType = actionType;
    }

    public String getFromStatus()
    {
        return fromStatus;
    }

    public void setFromStatus(String fromStatus)
    {
        this.fromStatus = fromStatus;
    }

    public String getToStatus()
    {
        return toStatus;
    }

    public void setToStatus(String toStatus)
    {
        this.toStatus = toStatus;
    }

    public String getOperatorId()
    {
        return operatorId;
    }

    public void setOperatorId(String operatorId)
    {
        this.operatorId = operatorId;
    }

    public String getOperatorName()
    {
        return operatorName;
    }

    public void setOperatorName(String operatorName)
    {
        this.operatorName = operatorName;
    }

    public String getOperatorRole()
    {
        return operatorRole;
    }

    public void setOperatorRole(String operatorRole)
    {
        this.operatorRole = operatorRole;
    }

    public Date getCreateTime()
    {
        return createTime;
    }

    public void setCreateTime(Date createTime)
    {
        this.createTime = createTime;
    }
}
