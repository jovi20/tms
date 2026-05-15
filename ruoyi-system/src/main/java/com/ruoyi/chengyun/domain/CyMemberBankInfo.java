package com.ruoyi.chengyun.domain;

import com.ruoyi.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

public class CyMemberBankInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private String id;
    private String memberId;
    private String accountName;
    private String bankName;
    private String paySysBankCode;
    private String bankCardNo;
    private String isDefault;
    private String status;

    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public String getMemberId()
    {
        return memberId;
    }

    public void setMemberId(String memberId)
    {
        this.memberId = memberId;
    }

    public String getAccountName()
    {
        return accountName;
    }

    public void setAccountName(String accountName)
    {
        this.accountName = accountName;
    }

    public String getBankName()
    {
        return bankName;
    }

    public void setBankName(String bankName)
    {
        this.bankName = bankName;
    }

    public String getPaySysBankCode()
    {
        return paySysBankCode;
    }

    public void setPaySysBankCode(String paySysBankCode)
    {
        this.paySysBankCode = paySysBankCode;
    }

    public String getBankCardNo()
    {
        return bankCardNo;
    }

    public void setBankCardNo(String bankCardNo)
    {
        this.bankCardNo = bankCardNo;
    }

    public String getIsDefault()
    {
        return isDefault;
    }

    public void setIsDefault(String isDefault)
    {
        this.isDefault = isDefault;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    @Override
    public String toString()
    {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("id", getId())
                .append("memberId", getMemberId())
                .append("accountName", getAccountName())
                .append("bankName", getBankName())
                .append("paySysBankCode", getPaySysBankCode())
                .append("bankCardNo", getBankCardNo())
                .append("isDefault", getIsDefault())
                .append("status", getStatus())
                .toString();
    }
}
