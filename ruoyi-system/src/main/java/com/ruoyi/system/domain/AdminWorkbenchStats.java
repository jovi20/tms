package com.ruoyi.system.domain;

import java.io.Serializable;

/**
 * 管理端工作台统计数据。
 */
public class AdminWorkbenchStats implements Serializable
{
    private static final long serialVersionUID = 1L;

    private Long pendingReimbAuditCount;
    private Long pendingSettlementBatchCount;
    private Long abnormalReimbCount;
    private Long finishedReimbCount;
    private Long finishedSettlementCount;
    private Long pendingClientReimbAuditCount;
    private Long pendingClientSettlementAuditCount;
    private Long pendingPaymentApplyCount;

    public Long getPendingReimbAuditCount()
    {
        return pendingReimbAuditCount;
    }

    public void setPendingReimbAuditCount(Long pendingReimbAuditCount)
    {
        this.pendingReimbAuditCount = pendingReimbAuditCount;
    }

    public Long getPendingSettlementBatchCount()
    {
        return pendingSettlementBatchCount;
    }

    public void setPendingSettlementBatchCount(Long pendingSettlementBatchCount)
    {
        this.pendingSettlementBatchCount = pendingSettlementBatchCount;
    }

    public Long getAbnormalReimbCount()
    {
        return abnormalReimbCount;
    }

    public void setAbnormalReimbCount(Long abnormalReimbCount)
    {
        this.abnormalReimbCount = abnormalReimbCount;
    }

    public Long getFinishedReimbCount()
    {
        return finishedReimbCount;
    }

    public void setFinishedReimbCount(Long finishedReimbCount)
    {
        this.finishedReimbCount = finishedReimbCount;
    }

    public Long getFinishedSettlementCount()
    {
        return finishedSettlementCount;
    }

    public void setFinishedSettlementCount(Long finishedSettlementCount)
    {
        this.finishedSettlementCount = finishedSettlementCount;
    }

    public Long getPendingClientReimbAuditCount()
    {
        return pendingClientReimbAuditCount;
    }

    public void setPendingClientReimbAuditCount(Long pendingClientReimbAuditCount)
    {
        this.pendingClientReimbAuditCount = pendingClientReimbAuditCount;
    }

    public Long getPendingClientSettlementAuditCount()
    {
        return pendingClientSettlementAuditCount;
    }

    public void setPendingClientSettlementAuditCount(Long pendingClientSettlementAuditCount)
    {
        this.pendingClientSettlementAuditCount = pendingClientSettlementAuditCount;
    }

    public Long getPendingPaymentApplyCount()
    {
        return pendingPaymentApplyCount;
    }

    public void setPendingPaymentApplyCount(Long pendingPaymentApplyCount)
    {
        this.pendingPaymentApplyCount = pendingPaymentApplyCount;
    }
}
