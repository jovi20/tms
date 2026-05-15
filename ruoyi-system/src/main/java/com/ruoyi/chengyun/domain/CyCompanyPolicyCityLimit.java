package com.ruoyi.chengyun.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 企业政策配置-城市限额明细表 t_cy_company_policy_city_limit
 * 
 * @author ruoyi
 */
public class CyCompanyPolicyCityLimit extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private String id;

    /** 类目配置ID（关联t_cy_company_travel_category） */
    @Excel(name = "类目配置ID")
    private String categoryId;

    /** 城市类型名称（企业自定义，如：一线城市） */
    @Excel(name = "城市类型名称")
    private String cityTypeName;

    /** 城市类型编码（字典：cy_city_type） */
    @Excel(name = "城市类型编码")
    private String cityTypeCode;

    /** 限额金额 */
    @Excel(name = "限额金额")
    private BigDecimal limitAmount;

    /** 排序 */
    @Excel(name = "排序")
    private Integer sortOrder;

    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public String getCategoryId()
    {
        return categoryId;
    }

    public void setCategoryId(String categoryId)
    {
        this.categoryId = categoryId;
    }

    public String getCityTypeName()
    {
        return cityTypeName;
    }

    public void setCityTypeName(String cityTypeName)
    {
        this.cityTypeName = cityTypeName;
    }

    public String getCityTypeCode()
    {
        return cityTypeCode;
    }

    public void setCityTypeCode(String cityTypeCode)
    {
        this.cityTypeCode = cityTypeCode;
    }

    public BigDecimal getLimitAmount()
    {
        return limitAmount;
    }

    public void setLimitAmount(BigDecimal limitAmount)
    {
        this.limitAmount = limitAmount;
    }

    public Integer getSortOrder()
    {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder)
    {
        this.sortOrder = sortOrder;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("categoryId", getCategoryId())
            .append("cityTypeName", getCityTypeName())
            .append("cityTypeCode", getCityTypeCode())
            .append("limitAmount", getLimitAmount())
            .append("sortOrder", getSortOrder())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
