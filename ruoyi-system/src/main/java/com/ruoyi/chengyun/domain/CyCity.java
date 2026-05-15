package com.ruoyi.chengyun.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

public class CyCity
{
    private String cityCode;
    private String cityShortName;
    private String cityFullName;
    private String parentCode;
    private String parentName;
    private Integer cityLevel;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    public String getCityCode()
    {
        return cityCode;
    }

    public void setCityCode(String cityCode)
    {
        this.cityCode = cityCode;
    }

    public String getCityShortName()
    {
        return cityShortName;
    }

    public void setCityShortName(String cityShortName)
    {
        this.cityShortName = cityShortName;
    }

    public String getCityFullName()
    {
        return cityFullName;
    }

    public void setCityFullName(String cityFullName)
    {
        this.cityFullName = cityFullName;
    }

    public String getParentCode()
    {
        return parentCode;
    }

    public void setParentCode(String parentCode)
    {
        this.parentCode = parentCode;
    }

    public String getParentName()
    {
        return parentName;
    }

    public void setParentName(String parentName)
    {
        this.parentName = parentName;
    }

    public Integer getCityLevel()
    {
        return cityLevel;
    }

    public void setCityLevel(Integer cityLevel)
    {
        this.cityLevel = cityLevel;
    }

    public Date getCreateTime()
    {
        return createTime;
    }

    public void setCreateTime(Date createTime)
    {
        this.createTime = createTime;
    }

    public String getCityName()
    {
        return cityShortName;
    }

    public String getDictValue()
    {
        return cityCode;
    }

    public String getDictLabel()
    {
        return cityShortName;
    }
}
