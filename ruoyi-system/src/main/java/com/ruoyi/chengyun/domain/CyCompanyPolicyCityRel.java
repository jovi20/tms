package com.ruoyi.chengyun.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 企业政策配置-城市关联表 t_cy_company_policy_city_rel
 * 
 * @author ruoyi
 */
public class CyCompanyPolicyCityRel extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private String id;

    /** 城市限额ID */
    @Excel(name = "城市限额ID")
    private String cityLimitId;

    /** 城市编码（字典：cy_city_list） */
    @Excel(name = "城市编码")
    private String cityCode;

    /** 城市名称 */
    @Excel(name = "城市名称")
    private String cityName;

    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public String getCityLimitId()
    {
        return cityLimitId;
    }

    public void setCityLimitId(String cityLimitId)
    {
        this.cityLimitId = cityLimitId;
    }

    public String getCityCode()
    {
        return cityCode;
    }

    public void setCityCode(String cityCode)
    {
        this.cityCode = cityCode;
    }

    public String getCityName()
    {
        return cityName;
    }

    public void setCityName(String cityName)
    {
        this.cityName = cityName;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("cityLimitId", getCityLimitId())
            .append("cityCode", getCityCode())
            .append("cityName", getCityName())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .toString();
    }
}
