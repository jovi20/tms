package com.ruoyi.chengyun.domain;

import java.math.BigDecimal;
import com.ruoyi.common.core.domain.BaseEntity;

public class ClientCompanyConfig extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private String id;
    private String companyId;
    private String companyName;
    private String subjectName;
    private BigDecimal taxRate;
    private String showProjectName;
    private String showProjectCode;
    private String showLoanAmount;
    private String status;
    private Integer accountCount;

    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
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

    public String getSubjectName()
    {
        return subjectName;
    }

    public void setSubjectName(String subjectName)
    {
        this.subjectName = subjectName;
    }

    public BigDecimal getTaxRate()
    {
        return taxRate;
    }

    public void setTaxRate(BigDecimal taxRate)
    {
        this.taxRate = taxRate;
    }

    public String getShowProjectName()
    {
        return showProjectName;
    }

    public void setShowProjectName(String showProjectName)
    {
        this.showProjectName = showProjectName;
    }

    public String getShowProjectCode()
    {
        return showProjectCode;
    }

    public void setShowProjectCode(String showProjectCode)
    {
        this.showProjectCode = showProjectCode;
    }

    public String getShowLoanAmount()
    {
        return showLoanAmount;
    }

    public void setShowLoanAmount(String showLoanAmount)
    {
        this.showLoanAmount = showLoanAmount;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public Integer getAccountCount()
    {
        return accountCount;
    }

    public void setAccountCount(Integer accountCount)
    {
        this.accountCount = accountCount;
    }
}
