package com.ruoyi.chengyun.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.Date;

/**
 * 报销住宿明细对象 t_cy_reimb_lodging_info
 */
public class CyReimbLodgingInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private String id;
    private String applicationId;
    private String location;
    private String locationCode;
    private String hotelName;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date checkInDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date checkOutDate;

    private String receiptIds;
    private Integer receiptCount;
    private String status;

    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public String getApplicationId()
    {
        return applicationId;
    }

    public void setApplicationId(String applicationId)
    {
        this.applicationId = applicationId;
    }

    public String getLocation()
    {
        return location;
    }

    public void setLocation(String location)
    {
        this.location = location;
    }

    public String getLocationCode()
    {
        return locationCode;
    }

    public void setLocationCode(String locationCode)
    {
        this.locationCode = locationCode;
    }

    public String getHotelName()
    {
        return hotelName;
    }

    public void setHotelName(String hotelName)
    {
        this.hotelName = hotelName;
    }

    public Date getCheckInDate()
    {
        return checkInDate;
    }

    public void setCheckInDate(Date checkInDate)
    {
        this.checkInDate = checkInDate;
    }

    public Date getCheckOutDate()
    {
        return checkOutDate;
    }

    public void setCheckOutDate(Date checkOutDate)
    {
        this.checkOutDate = checkOutDate;
    }

    public String getReceiptIds()
    {
        return receiptIds;
    }

    public void setReceiptIds(String receiptIds)
    {
        this.receiptIds = receiptIds;
    }

    public Integer getReceiptCount()
    {
        return receiptCount;
    }

    public void setReceiptCount(Integer receiptCount)
    {
        this.receiptCount = receiptCount;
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
                .append("applicationId", getApplicationId())
                .append("location", getLocation())
                .append("locationCode", getLocationCode())
                .append("hotelName", getHotelName())
                .append("checkInDate", getCheckInDate())
                .append("checkOutDate", getCheckOutDate())
                .append("receiptIds", getReceiptIds())
                .append("receiptCount", getReceiptCount())
                .append("status", getStatus())
                .append("createBy", getCreateBy())
                .append("createTime", getCreateTime())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .toString();
    }
}
