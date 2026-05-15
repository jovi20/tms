package com.ruoyi.chengyun.domain;

import java.util.Date;
import com.ruoyi.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

public class CyEmployeeInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private String employeeId;

    private String employeeName;

    private String idCardNo;

    private String companyId;

    private String companyName;

    private String departmentId;

    private String departmentName;

    private String subjectName;

    private String mobile;

    private String appPassword;

    private String appSalt;

    private String appForceReset;

    private Date appPwdUpdateTime;

    private Date appLastLoginTime;

    private String status;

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

    public String getIdCardNo()
    {
        return idCardNo;
    }

    public void setIdCardNo(String idCardNo)
    {
        this.idCardNo = idCardNo;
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

    public String getDepartmentId()
    {
        return departmentId;
    }

    public void setDepartmentId(String departmentId)
    {
        this.departmentId = departmentId;
    }

    public String getDepartmentName()
    {
        return departmentName;
    }

    public void setDepartmentName(String departmentName)
    {
        this.departmentName = departmentName;
    }

    public String getSubjectName()
    {
        return subjectName;
    }

    public void setSubjectName(String subjectName)
    {
        this.subjectName = subjectName;
    }

    public String getMobile()
    {
        return mobile;
    }

    public void setMobile(String mobile)
    {
        this.mobile = mobile;
    }

    public String getAppPassword()
    {
        return appPassword;
    }

    public void setAppPassword(String appPassword)
    {
        this.appPassword = appPassword;
    }

    public String getAppSalt()
    {
        return appSalt;
    }

    public void setAppSalt(String appSalt)
    {
        this.appSalt = appSalt;
    }

    public String getAppForceReset()
    {
        return appForceReset;
    }

    public void setAppForceReset(String appForceReset)
    {
        this.appForceReset = appForceReset;
    }

    public Date getAppPwdUpdateTime()
    {
        return appPwdUpdateTime;
    }

    public void setAppPwdUpdateTime(Date appPwdUpdateTime)
    {
        this.appPwdUpdateTime = appPwdUpdateTime;
    }

    public Date getAppLastLoginTime()
    {
        return appLastLoginTime;
    }

    public void setAppLastLoginTime(Date appLastLoginTime)
    {
        this.appLastLoginTime = appLastLoginTime;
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
            .append("employeeId", getEmployeeId())
            .append("employeeName", getEmployeeName())
            .append("idCardNo", getIdCardNo())
            .append("companyId", getCompanyId())
            .append("companyName", getCompanyName())
            .append("departmentId", getDepartmentId())
            .append("departmentName", getDepartmentName())
            .append("subjectName", getSubjectName())
            .append("mobile", getMobile())
            .append("appForceReset", getAppForceReset())
            .append("appPwdUpdateTime", getAppPwdUpdateTime())
            .append("appLastLoginTime", getAppLastLoginTime())
            .append("status", getStatus())
            .toString();
    }
}
