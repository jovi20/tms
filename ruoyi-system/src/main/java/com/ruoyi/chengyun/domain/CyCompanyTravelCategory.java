package com.ruoyi.chengyun.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 企业差旅报销类目启用表 t_cy_company_travel_category
 * 
 * @author ruoyi
 */
public class CyCompanyTravelCategory extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private String id;

    /** 企业ID */
    @Excel(name = "企业ID")
    private String companyId;

    /** 政策配置ID（关联t_cy_company_policy_config） */
    @Excel(name = "政策配置ID")
    private String policyId;

    /** 类目编码（字典：cl_reimb_category） */
    @Excel(name = "类目编码")
    private String categoryCode;

    /** 类目名称 */
    @Excel(name = "类目名称")
    private String categoryName;

    /** 是否启用（0停用 1启用） */
    @Excel(name = "是否启用", readConverterExp = "0=停用,1=启用")
    private String enabled;

    /** 配置类型（1补助 2限额） */
    @Excel(name = "配置类型", readConverterExp = "1=补助,2=限额")
    private String configType;

    /** 补助金额（config_type=1时有效） */
    @Excel(name = "补助金额")
    private java.math.BigDecimal amount;

    /** 限额类型（1统一限额 2城市限额） */
    @Excel(name = "限额类型", readConverterExp = "1=统一限额,2=城市限额")
    private String limitType;

    /** 统一限额金额（limit_type=1时有效） */
    @Excel(name = "统一限额金额")
    private java.math.BigDecimal unifiedLimit;

    /** 排序 */
    @Excel(name = "排序")
    private Integer sortOrder;

    /** 关联票据行业（1酒店 3交通 2其他，多个用逗号分隔） */
    private String receiptIndustries;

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

    public String getPolicyId()
    {
        return policyId;
    }

    public void setPolicyId(String policyId)
    {
        this.policyId = policyId;
    }

    public String getCategoryCode()
    {
        return categoryCode;
    }

    public void setCategoryCode(String categoryCode)
    {
        this.categoryCode = categoryCode;
    }

    public String getCategoryName()
    {
        return categoryName;
    }

    public void setCategoryName(String categoryName)
    {
        this.categoryName = categoryName;
    }

    public String getEnabled()
    {
        return enabled;
    }

    public void setEnabled(String enabled)
    {
        this.enabled = enabled;
    }

    public String getConfigType()
    {
        return configType;
    }

    public void setConfigType(String configType)
    {
        this.configType = configType;
    }

    public String getLimitType()
    {
        return limitType;
    }

    public void setLimitType(String limitType)
    {
        this.limitType = limitType;
    }

    public java.math.BigDecimal getAmount()
    {
        return amount;
    }

    public void setAmount(java.math.BigDecimal amount)
    {
        this.amount = amount;
    }

    public java.math.BigDecimal getUnifiedLimit()
    {
        return unifiedLimit;
    }

    public void setUnifiedLimit(java.math.BigDecimal unifiedLimit)
    {
        this.unifiedLimit = unifiedLimit;
    }

    public Integer getSortOrder()
    {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder)
    {
        this.sortOrder = sortOrder;
    }

    public String getReceiptIndustries()
    {
        return receiptIndustries;
    }

    public void setReceiptIndustries(String receiptIndustries)
    {
        this.receiptIndustries = receiptIndustries;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("companyId", getCompanyId())
            .append("policyId", getPolicyId())
            .append("categoryCode", getCategoryCode())
            .append("categoryName", getCategoryName())
            .append("enabled", getEnabled())
            .append("configType", getConfigType())
            .append("amount", getAmount())
            .append("limitType", getLimitType())
            .append("unifiedLimit", getUnifiedLimit())
            .append("sortOrder", getSortOrder())
            .append("receiptIndustries", getReceiptIndustries())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
