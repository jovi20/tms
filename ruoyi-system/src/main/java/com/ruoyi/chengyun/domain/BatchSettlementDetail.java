package com.ruoyi.chengyun.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 批次结算单明细对象 t_batch_settlement_detail
 */
public class BatchSettlementDetail extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private String id;
    private String settlementId;

    @Excel(name = "结算单号")
    private String settlementNo;

    @Excel(name = "企业名称")
    private String companyName;

    private String settlementStatus;

    private String applicationId;

    @Excel(name = "报销单号")
    private String applicationNo;

    @Excel(name = "姓名")
    private String employeeName;

    @Excel(name = "身份证号")
    private String idCardNo;

    @Excel(name = "部门")
    private String departmentName;

    @Excel(name = "科目")
    private String reimbType;

    @Excel(name = "出差城市")
    private String travelCity;

    @Excel(name = "出差开始时间", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date travelStartDate;

    @Excel(name = "出差天数")
    private Integer travelDays;

    @Excel(name = "交通费")
    private BigDecimal transportAmount;

    @Excel(name = "住宿费")
    private BigDecimal lodgingAmount;

    @Excel(name = "其他费用")
    private BigDecimal otherAmount;

    @Excel(name = "费用合计")
    private BigDecimal reimburseAmount;

    @Excel(name = "开户行")
    private String bankName;

    @Excel(name = "联行号")
    private String paySysBankCode;

    @Excel(name = "银行卡号")
    private String bankCardNo;

    @Excel(name = "是否包含专票")
    private String hasSpecialInvoice;

    @Excel(name = "专票数")
    private Integer specialInvoiceCount;

    @Excel(name = "付款金额")
    private BigDecimal paymentAmount;

    @Excel(name = "税率")
    private BigDecimal taxRate;

    private String dataSource;
    private String paperImageUrl;
    private String returnStatus;
    private String returnBy;
    private String returnName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date returnTime;

    private String returnRemark;

    @Excel(name = "付款明细状态")
    private String paymentStatus;

    @Excel(name = "付款退回原因")
    private String paymentReturnReason;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date paymentReturnTime;

    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public String getSettlementId()
    {
        return settlementId;
    }

    public void setSettlementId(String settlementId)
    {
        this.settlementId = settlementId;
    }

    public String getSettlementNo()
    {
        return settlementNo;
    }

    public void setSettlementNo(String settlementNo)
    {
        this.settlementNo = settlementNo;
    }

    public String getCompanyName()
    {
        return companyName;
    }

    public void setCompanyName(String companyName)
    {
        this.companyName = companyName;
    }

    public String getSettlementStatus()
    {
        return settlementStatus;
    }

    public void setSettlementStatus(String settlementStatus)
    {
        this.settlementStatus = settlementStatus;
    }

    public String getApplicationId()
    {
        return applicationId;
    }

    public void setApplicationId(String applicationId)
    {
        this.applicationId = applicationId;
    }

    public String getApplicationNo()
    {
        return applicationNo;
    }

    public void setApplicationNo(String applicationNo)
    {
        this.applicationNo = applicationNo;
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

    public String getDepartmentName()
    {
        return departmentName;
    }

    public void setDepartmentName(String departmentName)
    {
        this.departmentName = departmentName;
    }

    public String getReimbType()
    {
        return reimbType;
    }

    public void setReimbType(String reimbType)
    {
        this.reimbType = reimbType;
    }

    public String getTravelCity()
    {
        return travelCity;
    }

    public void setTravelCity(String travelCity)
    {
        this.travelCity = travelCity;
    }

    public Date getTravelStartDate()
    {
        return travelStartDate;
    }

    public void setTravelStartDate(Date travelStartDate)
    {
        this.travelStartDate = travelStartDate;
    }

    public Integer getTravelDays()
    {
        return travelDays;
    }

    public void setTravelDays(Integer travelDays)
    {
        this.travelDays = travelDays;
    }

    public BigDecimal getTransportAmount()
    {
        return transportAmount;
    }

    public void setTransportAmount(BigDecimal transportAmount)
    {
        this.transportAmount = transportAmount;
    }

    public BigDecimal getLodgingAmount()
    {
        return lodgingAmount;
    }

    public void setLodgingAmount(BigDecimal lodgingAmount)
    {
        this.lodgingAmount = lodgingAmount;
    }

    public BigDecimal getOtherAmount()
    {
        return otherAmount;
    }

    public void setOtherAmount(BigDecimal otherAmount)
    {
        this.otherAmount = otherAmount;
    }

    public BigDecimal getReimburseAmount()
    {
        return reimburseAmount;
    }

    public void setReimburseAmount(BigDecimal reimburseAmount)
    {
        this.reimburseAmount = reimburseAmount;
    }

    public String getBankName()
    {
        return bankName;
    }

    public void setBankName(String bankName)
    {
        this.bankName = bankName;
    }

    public String getPaySysBankCode()
    {
        return paySysBankCode;
    }

    public void setPaySysBankCode(String paySysBankCode)
    {
        this.paySysBankCode = paySysBankCode;
    }

    public String getBankCardNo()
    {
        return bankCardNo;
    }

    public void setBankCardNo(String bankCardNo)
    {
        this.bankCardNo = bankCardNo;
    }

    public String getHasSpecialInvoice()
    {
        return hasSpecialInvoice;
    }

    public void setHasSpecialInvoice(String hasSpecialInvoice)
    {
        this.hasSpecialInvoice = hasSpecialInvoice;
    }

    public Integer getSpecialInvoiceCount()
    {
        return specialInvoiceCount;
    }

    public void setSpecialInvoiceCount(Integer specialInvoiceCount)
    {
        this.specialInvoiceCount = specialInvoiceCount;
    }

    public BigDecimal getPaymentAmount()
    {
        return paymentAmount;
    }

    public void setPaymentAmount(BigDecimal paymentAmount)
    {
        this.paymentAmount = paymentAmount;
    }

    public BigDecimal getTaxRate()
    {
        return taxRate;
    }

    public void setTaxRate(BigDecimal taxRate)
    {
        this.taxRate = taxRate;
    }

    public String getDataSource()
    {
        return dataSource;
    }

    public void setDataSource(String dataSource)
    {
        this.dataSource = dataSource;
    }

    public String getPaperImageUrl()
    {
        return paperImageUrl;
    }

    public void setPaperImageUrl(String paperImageUrl)
    {
        this.paperImageUrl = paperImageUrl;
    }

    public String getReturnStatus()
    {
        return returnStatus;
    }

    public void setReturnStatus(String returnStatus)
    {
        this.returnStatus = returnStatus;
    }

    public String getReturnBy()
    {
        return returnBy;
    }

    public void setReturnBy(String returnBy)
    {
        this.returnBy = returnBy;
    }

    public String getReturnName()
    {
        return returnName;
    }

    public void setReturnName(String returnName)
    {
        this.returnName = returnName;
    }

    public Date getReturnTime()
    {
        return returnTime;
    }

    public void setReturnTime(Date returnTime)
    {
        this.returnTime = returnTime;
    }

    public String getReturnRemark()
    {
        return returnRemark;
    }

    public void setReturnRemark(String returnRemark)
    {
        this.returnRemark = returnRemark;
    }

    public String getPaymentStatus()
    {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus)
    {
        this.paymentStatus = paymentStatus;
    }

    public String getPaymentReturnReason()
    {
        return paymentReturnReason;
    }

    public void setPaymentReturnReason(String paymentReturnReason)
    {
        this.paymentReturnReason = paymentReturnReason;
    }

    public Date getPaymentReturnTime()
    {
        return paymentReturnTime;
    }

    public void setPaymentReturnTime(Date paymentReturnTime)
    {
        this.paymentReturnTime = paymentReturnTime;
    }
}
