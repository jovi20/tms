package com.ruoyi.chengyun.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 批次结算单对象 t_batch_settlement
 */
public class BatchSettlement extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private String id;
    private String settlementNo;
    private String companyId;
    private String companyName;
    private Long applicationCount;
    private BigDecimal totalAmount;
    private BigDecimal payableAmount;
    private BigDecimal taxRate;
    private String status;
    private String auditBy;
    private String auditName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date auditTime;

    private String auditRemark;
    private String paymentBy;
    private String paymentName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date paymentTime;

    private String paymentRemark;
    private String emailNoticeStatus;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date emailNoticeTime;

    private String emailNoticeError;

    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public String getSettlementNo()
    {
        return settlementNo;
    }

    public void setSettlementNo(String settlementNo)
    {
        this.settlementNo = settlementNo;
    }

    public String getCompanyId()
    {
        return companyId;
    }

    public void setCompanyId(String companyId)
    {
        this.companyId = companyId;
    }

    public String getCompanyName()
    {
        return companyName;
    }

    public void setCompanyName(String companyName)
    {
        this.companyName = companyName;
    }

    public Long getApplicationCount()
    {
        return applicationCount;
    }

    public void setApplicationCount(Long applicationCount)
    {
        this.applicationCount = applicationCount;
    }

    public BigDecimal getTotalAmount()
    {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount)
    {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getPayableAmount()
    {
        return payableAmount;
    }

    public void setPayableAmount(BigDecimal payableAmount)
    {
        this.payableAmount = payableAmount;
    }

    public BigDecimal getTaxRate()
    {
        return taxRate;
    }

    public void setTaxRate(BigDecimal taxRate)
    {
        this.taxRate = taxRate;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getAuditBy()
    {
        return auditBy;
    }

    public void setAuditBy(String auditBy)
    {
        this.auditBy = auditBy;
    }

    public String getAuditName()
    {
        return auditName;
    }

    public void setAuditName(String auditName)
    {
        this.auditName = auditName;
    }

    public Date getAuditTime()
    {
        return auditTime;
    }

    public void setAuditTime(Date auditTime)
    {
        this.auditTime = auditTime;
    }

    public String getAuditRemark()
    {
        return auditRemark;
    }

    public void setAuditRemark(String auditRemark)
    {
        this.auditRemark = auditRemark;
    }

    public String getPaymentBy()
    {
        return paymentBy;
    }

    public void setPaymentBy(String paymentBy)
    {
        this.paymentBy = paymentBy;
    }

    public String getPaymentName()
    {
        return paymentName;
    }

    public void setPaymentName(String paymentName)
    {
        this.paymentName = paymentName;
    }

    public Date getPaymentTime()
    {
        return paymentTime;
    }

    public void setPaymentTime(Date paymentTime)
    {
        this.paymentTime = paymentTime;
    }

    public String getPaymentRemark()
    {
        return paymentRemark;
    }

    public void setPaymentRemark(String paymentRemark)
    {
        this.paymentRemark = paymentRemark;
    }

    public String getEmailNoticeStatus()
    {
        return emailNoticeStatus;
    }

    public void setEmailNoticeStatus(String emailNoticeStatus)
    {
        this.emailNoticeStatus = emailNoticeStatus;
    }

    public Date getEmailNoticeTime()
    {
        return emailNoticeTime;
    }

    public void setEmailNoticeTime(Date emailNoticeTime)
    {
        this.emailNoticeTime = emailNoticeTime;
    }

    public String getEmailNoticeError()
    {
        return emailNoticeError;
    }

    public void setEmailNoticeError(String emailNoticeError)
    {
        this.emailNoticeError = emailNoticeError;
    }
}
