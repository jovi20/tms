package com.ruoyi.chengyun.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 报销行程信息对象 t_cy_reimb_trip_info
 * 
 * @author ruoyi
 * @date 2026-04-29
 */
public class CyReimbTripInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private String id;

    /** 报销申请ID */
    private String applicationId;

    /** 行程类型（1火车 2飞机 3其他） */
    private String tripType;

    /** 出发地 */
    private String departureCity;

    /** 目的地 */
    private String destinationCity;

    /** 出发时间（精确到小时） */
    @JsonFormat(pattern = "yyyy-MM-dd HH")
    private Date departureTime;

    /** 到达时间（精确到小时） */
    @JsonFormat(pattern = "yyyy-MM-dd HH")
    private Date arrivalTime;

    /** 车次/航班号 */
    private String trainFlightNumber;

    /** 座位号/舱位 */
    private String seatInfo;

    /** 票价 */
    private java.math.BigDecimal ticketPrice;

    /** 关联的票据ID */
    private String receiptId;

    /** 关联票据ID列表JSON */
    private String receiptIds;

    /** 关联票据数量 */
    private Integer receiptCount;

    /** 状态（0正常 1删除） */
    private String status;

    public void setId(String id) 
    {
        this.id = id;
    }

    public String getId() 
    {
        return id;
    }

    public void setApplicationId(String applicationId) 
    {
        this.applicationId = applicationId;
    }

    public String getApplicationId() 
    {
        return applicationId;
    }

    public void setTripType(String tripType) 
    {
        this.tripType = tripType;
    }

    public String getTripType() 
    {
        return tripType;
    }

    public void setDepartureCity(String departureCity) 
    {
        this.departureCity = departureCity;
    }

    public String getDepartureCity() 
    {
        return departureCity;
    }

    public void setDestinationCity(String destinationCity) 
    {
        this.destinationCity = destinationCity;
    }

    public String getDestinationCity() 
    {
        return destinationCity;
    }

    public void setDepartureTime(Date departureTime) 
    {
        this.departureTime = departureTime;
    }

    public Date getDepartureTime() 
    {
        return departureTime;
    }

    public void setArrivalTime(Date arrivalTime) 
    {
        this.arrivalTime = arrivalTime;
    }

    public Date getArrivalTime() 
    {
        return arrivalTime;
    }

    public void setTrainFlightNumber(String trainFlightNumber) 
    {
        this.trainFlightNumber = trainFlightNumber;
    }

    public String getTrainFlightNumber() 
    {
        return trainFlightNumber;
    }

    public void setSeatInfo(String seatInfo) 
    {
        this.seatInfo = seatInfo;
    }

    public String getSeatInfo() 
    {
        return seatInfo;
    }

    public void setTicketPrice(java.math.BigDecimal ticketPrice) 
    {
        this.ticketPrice = ticketPrice;
    }

    public java.math.BigDecimal getTicketPrice() 
    {
        return ticketPrice;
    }

    public void setReceiptId(String receiptId) 
    {
        this.receiptId = receiptId;
    }

    public String getReceiptId() 
    {
        return receiptId;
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

    public void setStatus(String status) 
    {
        this.status = status;
    }

    public String getStatus() 
    {
        return status;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("applicationId", getApplicationId())
            .append("tripType", getTripType())
            .append("departureCity", getDepartureCity())
            .append("destinationCity", getDestinationCity())
            .append("departureTime", getDepartureTime())
            .append("arrivalTime", getArrivalTime())
            .append("trainFlightNumber", getTrainFlightNumber())
            .append("seatInfo", getSeatInfo())
            .append("ticketPrice", getTicketPrice())
            .append("receiptId", getReceiptId())
            .append("receiptIds", getReceiptIds())
            .append("receiptCount", getReceiptCount())
            .append("status", getStatus())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
