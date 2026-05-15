package com.ruoyi.chengyun.domain;

import java.io.Serializable;
import java.util.Date;

public class MobileAuthSession implements Serializable
{
    private static final long serialVersionUID = 1L;

    private String token;

    private String employeeId;

    private String employeeName;

    private String mobile;

    private boolean resetRequired;

    private Date loginTime;

    public String getToken()
    {
        return token;
    }

    public void setToken(String token)
    {
        this.token = token;
    }

    public String getEmployeeId()
    {
        return employeeId;
    }

    public void setEmployeeId(String employeeId)
    {
        this.employeeId = employeeId;
    }

    public String getEmployeeName()
    {
        return employeeName;
    }

    public void setEmployeeName(String employeeName)
    {
        this.employeeName = employeeName;
    }

    public String getMobile()
    {
        return mobile;
    }

    public void setMobile(String mobile)
    {
        this.mobile = mobile;
    }

    public boolean isResetRequired()
    {
        return resetRequired;
    }

    public void setResetRequired(boolean resetRequired)
    {
        this.resetRequired = resetRequired;
    }

    public Date getLoginTime()
    {
        return loginTime;
    }

    public void setLoginTime(Date loginTime)
    {
        this.loginTime = loginTime;
    }
}
