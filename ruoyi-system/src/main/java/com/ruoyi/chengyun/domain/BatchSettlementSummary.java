package com.ruoyi.chengyun.domain;

import java.math.BigDecimal;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 批次结算创建页企业维度汇总。
 */
public class BatchSettlementSummary extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private String companyId;
    private String companyName;
    private Long applicationCount;
    private BigDecimal totalAmount;
    private BigDecimal payableAmount;
    private BigDecimal taxRate;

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
}
