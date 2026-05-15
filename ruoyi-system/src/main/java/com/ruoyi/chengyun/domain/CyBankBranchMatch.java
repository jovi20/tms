package com.ruoyi.chengyun.domain;

import java.io.Serializable;

public class CyBankBranchMatch implements Serializable
{
    private static final long serialVersionUID = 1L;

    private String bankName;
    private String paySysBankCode;
    private String matchType;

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

    public String getMatchType()
    {
        return matchType;
    }

    public void setMatchType(String matchType)
    {
        this.matchType = matchType;
    }
}
