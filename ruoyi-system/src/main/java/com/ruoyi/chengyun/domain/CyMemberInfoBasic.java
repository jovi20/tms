package com.ruoyi.chengyun.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 人员基本信息表 t_cy_member_info_basic
 * 
 * @author ruoyi
 */
public class CyMemberInfoBasic extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID（人员ID） */
    private String id;

    /** 姓名 */
    private String name;

    /** 所属公司ID */
    private String belongCompanyId;

    private String idCardNo;

    private String departmentId;

    private String departmentName;

    private String mobile;

    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public String getBelongCompanyId()
    {
        return belongCompanyId;
    }

    public void setBelongCompanyId(String belongCompanyId)
    {
        this.belongCompanyId = belongCompanyId;
    }

    public String getIdCardNo()
    {
        return idCardNo;
    }

    public void setIdCardNo(String idCardNo)
    {
        this.idCardNo = idCardNo;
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

    public String getMobile()
    {
        return mobile;
    }

    public void setMobile(String mobile)
    {
        this.mobile = mobile;
    }

    @Override
    public String toString()
    {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("name", getName())
            .append("belongCompanyId", getBelongCompanyId())
            .append("idCardNo", getIdCardNo())
            .append("departmentId", getDepartmentId())
            .append("departmentName", getDepartmentName())
            .append("mobile", getMobile())
            .toString();
    }
}
