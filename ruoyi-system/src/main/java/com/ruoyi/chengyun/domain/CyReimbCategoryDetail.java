package com.ruoyi.chengyun.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 报销申请类目明细对象 t_cy_reimb_category_detail
 * 
 * @author ruoyi
 * @date 2026-04-27
 */
public class CyReimbCategoryDetail
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private String id;

    /** 申请单ID */
    private String applicationId;

    /** 类目编码 */
    private String categoryCode;

    /** 类目名称 */
    private String categoryName;

    /** 配置类型：1-补助，2-限额 */
    private String configType;

    /** 票据ID列表JSON */
    private String receiptIds;

    /** 票据数量 */
    private Integer receiptCount;

    /** 票据总额 */
    private BigDecimal receiptTotalAmount;

    /** 每天限额 */
    private BigDecimal limitPerDay;

    /** 政策最大额 */
    private BigDecimal policyMaxAmount;

    /** 实际最大额（min(政策限额,票据金额)） */
    private BigDecimal actualMaxAmount;

    /** 每天补助额 */
    private BigDecimal subsidyPerDay;

    /** 手动输入补助金额 */
    private BigDecimal manualSubsidyAmount;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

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

    public void setCategoryCode(String categoryCode) 
    {
        this.categoryCode = categoryCode;
    }

    public String getCategoryCode() 
    {
        return categoryCode;
    }

    public void setCategoryName(String categoryName) 
    {
        this.categoryName = categoryName;
    }

    public String getCategoryName() 
    {
        return categoryName;
    }

    public void setConfigType(String configType) 
    {
        this.configType = configType;
    }

    public String getConfigType() 
    {
        return configType;
    }

    public void setReceiptIds(String receiptIds) 
    {
        this.receiptIds = receiptIds;
    }

    public String getReceiptIds() 
    {
        return receiptIds;
    }

    public void setReceiptCount(Integer receiptCount) 
    {
        this.receiptCount = receiptCount;
    }

    public Integer getReceiptCount() 
    {
        return receiptCount;
    }

    public void setReceiptTotalAmount(BigDecimal receiptTotalAmount) 
    {
        this.receiptTotalAmount = receiptTotalAmount;
    }

    public BigDecimal getReceiptTotalAmount() 
    {
        return receiptTotalAmount;
    }

    public void setLimitPerDay(BigDecimal limitPerDay) 
    {
        this.limitPerDay = limitPerDay;
    }

    public BigDecimal getLimitPerDay() 
    {
        return limitPerDay;
    }

    public void setPolicyMaxAmount(BigDecimal policyMaxAmount) 
    {
        this.policyMaxAmount = policyMaxAmount;
    }

    public BigDecimal getPolicyMaxAmount() 
    {
        return policyMaxAmount;
    }

    public void setActualMaxAmount(BigDecimal actualMaxAmount) 
    {
        this.actualMaxAmount = actualMaxAmount;
    }

    public BigDecimal getActualMaxAmount() 
    {
        return actualMaxAmount;
    }

    public void setSubsidyPerDay(BigDecimal subsidyPerDay) 
    {
        this.subsidyPerDay = subsidyPerDay;
    }

    public BigDecimal getSubsidyPerDay() 
    {
        return subsidyPerDay;
    }

    public void setManualSubsidyAmount(BigDecimal manualSubsidyAmount) 
    {
        this.manualSubsidyAmount = manualSubsidyAmount;
    }

    public BigDecimal getManualSubsidyAmount() 
    {
        return manualSubsidyAmount;
    }

    public void setCreateTime(Date createTime) 
    {
        this.createTime = createTime;
    }

    public Date getCreateTime() 
    {
        return createTime;
    }

    public void setUpdateTime(Date updateTime) 
    {
        this.updateTime = updateTime;
    }

    public Date getUpdateTime() 
    {
        return updateTime;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("applicationId", getApplicationId())
            .append("categoryCode", getCategoryCode())
            .append("categoryName", getCategoryName())
            .append("configType", getConfigType())
            .append("receiptIds", getReceiptIds())
            .append("receiptCount", getReceiptCount())
            .append("receiptTotalAmount", getReceiptTotalAmount())
            .append("limitPerDay", getLimitPerDay())
            .append("policyMaxAmount", getPolicyMaxAmount())
            .append("actualMaxAmount", getActualMaxAmount())
            .append("subsidyPerDay", getSubsidyPerDay())
            .append("manualSubsidyAmount", getManualSubsidyAmount())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
