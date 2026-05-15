package com.ruoyi.chengyun.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 报销申请对象 t_cy_reimb_application
 * 
 * @author ruoyi
 * @date 2026-04-27
 */
public class CyReimbApplication extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private String id;

    /** 申请单号 */
    private String applicationNo;

    /** 企业ID */
    private String companyId;

    /** 企业名称 */
    private String companyName;

    /** 员工ID */
    private String employeeId;

    /** 员工姓名 */
    private String employeeName;

    /** 报销标题 */
    private String title;

    /** 报销类型 */
    private String reimbType;

    /** 出发地 */
    private String departureCity;

    /** 目的地 */
    private String destinationCity;

    /** 开始日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date startDate;

    /** 结束日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date endDate;

    /** 出差天数 */
    private Integer days;

    /** 出差事由 */
    private String reason;

    /** 项目名称 */
    private String projectName;

    /** 项目编码 */
    private String projectCode;

    /** 收款账户名称 */
    private String bankAccountName;

    /** 收款开户银行 */
    private String bankName;

    /** 收款联行号 */
    private String paySysBankCode;

    /** 收款银行卡号 */
    private String bankCardNo;

    /** 借款金额 */
    private BigDecimal loanAmount;

    /** 票据总额 */
    private BigDecimal receiptTotalAmount;

    /** 报销金额 */
    private BigDecimal reimburseAmount;

    /** 补助金额 */
    private BigDecimal subsidyAmount;

    /** 总金额（报销+补助） */
    private BigDecimal totalAmount;

    /** 校验状态：normal-正常，over-超标 */
    private String validationStatus;

    /** 报销校验状态：normal-正常，over-超标 */
    private String reimburseValidationStatus;

    /** 补助校验状态：normal-正常，over-超标 */
    private String subsidyValidationStatus;

    /** 最大报销限额 */
    private BigDecimal maxReimburseAmount;

    /** 最大补助限额 */
    private BigDecimal maxSubsidyAmount;

    /** 校验详情JSON */
    private String validationDetail;

    /** 是否有未验真票据：0-否，1-是 */
    private Integer hasUnverifiedReceipt;

    /** 是否需要邮寄票据：0-否，1-是 */
    private Integer needMailReceipt;

    /** 未验真票据ID列表JSON */
    private String unverifiedReceiptIds;

    /** 数据来源：员工-员工端录入 */
    private String dataSource;

    /** 结算单ID */
    private String settlementId;

    /** 状态：draft-草稿，submitted-已提交，approvedB-业务员已通过，rejectedB-业务员已拒绝，approvedC-客户已通过，rejectedC-客户已拒绝，settlement-结算单，cancelled-已取消，finished-已完成 */
    private String status;

    /** 提交时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date submitTime;

    /** 审批时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approveTime;

    /** 审批人ID */
    private String approverId;

    /** 审批意见 */
    private String approveRemark;

    /** 删除标志（0代表存在 2代表删除） */
    private String delFlag;

    public void setId(String id) 
    {
        this.id = id;
    }

    public String getId() 
    {
        return id;
    }

    public void setApplicationNo(String applicationNo) 
    {
        this.applicationNo = applicationNo;
    }

    public String getApplicationNo() 
    {
        return applicationNo;
    }

    public void setCompanyId(String companyId) 
    {
        this.companyId = companyId;
    }

    public String getCompanyId() 
    {
        return companyId;
    }

    public void setCompanyName(String companyName) 
    {
        this.companyName = companyName;
    }

    public String getCompanyName() 
    {
        return companyName;
    }

    public void setEmployeeId(String employeeId) 
    {
        this.employeeId = employeeId;
    }

    public String getEmployeeId() 
    {
        return employeeId;
    }

    public void setEmployeeName(String employeeName) 
    {
        this.employeeName = employeeName;
    }

    public String getEmployeeName() 
    {
        return employeeName;
    }

    public void setTitle(String title) 
    {
        this.title = title;
    }

    public String getTitle() 
    {
        return title;
    }

    public void setReimbType(String reimbType) 
    {
        this.reimbType = reimbType;
    }

    public String getReimbType() 
    {
        return reimbType;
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

    public void setStartDate(Date startDate) 
    {
        this.startDate = startDate;
    }

    public Date getStartDate() 
    {
        return startDate;
    }

    public void setEndDate(Date endDate) 
    {
        this.endDate = endDate;
    }

    public Date getEndDate() 
    {
        return endDate;
    }

    public void setDays(Integer days) 
    {
        this.days = days;
    }

    public Integer getDays() 
    {
        return days;
    }

    public void setReason(String reason) 
    {
        this.reason = reason;
    }

    public String getReason() 
    {
        return reason;
    }

    public String getProjectName()
    {
        return projectName;
    }

    public void setProjectName(String projectName)
    {
        this.projectName = projectName;
    }

    public String getProjectCode()
    {
        return projectCode;
    }

    public void setProjectCode(String projectCode)
    {
        this.projectCode = projectCode;
    }

    public String getBankAccountName()
    {
        return bankAccountName;
    }

    public void setBankAccountName(String bankAccountName)
    {
        this.bankAccountName = bankAccountName;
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

    public BigDecimal getLoanAmount()
    {
        return loanAmount;
    }

    public void setLoanAmount(BigDecimal loanAmount)
    {
        this.loanAmount = loanAmount;
    }

    public void setReceiptTotalAmount(BigDecimal receiptTotalAmount) 
    {
        this.receiptTotalAmount = receiptTotalAmount;
    }

    public BigDecimal getReceiptTotalAmount() 
    {
        return receiptTotalAmount;
    }

    public void setReimburseAmount(BigDecimal reimburseAmount) 
    {
        this.reimburseAmount = reimburseAmount;
    }

    public BigDecimal getReimburseAmount() 
    {
        return reimburseAmount;
    }

    public void setSubsidyAmount(BigDecimal subsidyAmount) 
    {
        this.subsidyAmount = subsidyAmount;
    }

    public BigDecimal getSubsidyAmount() 
    {
        return subsidyAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) 
    {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getTotalAmount() 
    {
        return totalAmount;
    }

    public void setValidationStatus(String validationStatus) 
    {
        this.validationStatus = validationStatus;
    }

    public String getValidationStatus() 
    {
        return validationStatus;
    }

    public void setReimburseValidationStatus(String reimburseValidationStatus) 
    {
        this.reimburseValidationStatus = reimburseValidationStatus;
    }

    public String getReimburseValidationStatus() 
    {
        return reimburseValidationStatus;
    }

    public void setSubsidyValidationStatus(String subsidyValidationStatus) 
    {
        this.subsidyValidationStatus = subsidyValidationStatus;
    }

    public String getSubsidyValidationStatus() 
    {
        return subsidyValidationStatus;
    }

    public void setMaxReimburseAmount(BigDecimal maxReimburseAmount) 
    {
        this.maxReimburseAmount = maxReimburseAmount;
    }

    public BigDecimal getMaxReimburseAmount() 
    {
        return maxReimburseAmount;
    }

    public void setMaxSubsidyAmount(BigDecimal maxSubsidyAmount) 
    {
        this.maxSubsidyAmount = maxSubsidyAmount;
    }

    public BigDecimal getMaxSubsidyAmount() 
    {
        return maxSubsidyAmount;
    }

    public void setValidationDetail(String validationDetail) 
    {
        this.validationDetail = validationDetail;
    }

    public String getValidationDetail() 
    {
        return validationDetail;
    }

    public void setHasUnverifiedReceipt(Integer hasUnverifiedReceipt) 
    {
        this.hasUnverifiedReceipt = hasUnverifiedReceipt;
    }

    public Integer getHasUnverifiedReceipt() 
    {
        return hasUnverifiedReceipt;
    }

    public void setNeedMailReceipt(Integer needMailReceipt) 
    {
        this.needMailReceipt = needMailReceipt;
    }

    public Integer getNeedMailReceipt() 
    {
        return needMailReceipt;
    }

    public void setUnverifiedReceiptIds(String unverifiedReceiptIds) 
    {
        this.unverifiedReceiptIds = unverifiedReceiptIds;
    }

    public String getUnverifiedReceiptIds() 
    {
        return unverifiedReceiptIds;
    }

    public void setDataSource(String dataSource) 
    {
        this.dataSource = dataSource;
    }

    public String getDataSource() 
    {
        return dataSource;
    }

    public String getSettlementId()
    {
        return settlementId;
    }

    public void setSettlementId(String settlementId)
    {
        this.settlementId = settlementId;
    }

    public void setStatus(String status) 
    {
        this.status = status;
    }

    public String getStatus() 
    {
        return status;
    }

    public void setSubmitTime(Date submitTime) 
    {
        this.submitTime = submitTime;
    }

    public Date getSubmitTime() 
    {
        return submitTime;
    }

    public void setApproveTime(Date approveTime) 
    {
        this.approveTime = approveTime;
    }

    public Date getApproveTime() 
    {
        return approveTime;
    }

    public void setApproverId(String approverId) 
    {
        this.approverId = approverId;
    }

    public String getApproverId() 
    {
        return approverId;
    }

    public void setApproveRemark(String approveRemark) 
    {
        this.approveRemark = approveRemark;
    }

    public String getApproveRemark() 
    {
        return approveRemark;
    }

    public void setDelFlag(String delFlag) 
    {
        this.delFlag = delFlag;
    }

    public String getDelFlag() 
    {
        return delFlag;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("applicationNo", getApplicationNo())
            .append("companyId", getCompanyId())
            .append("companyName", getCompanyName())
            .append("employeeId", getEmployeeId())
            .append("employeeName", getEmployeeName())
            .append("title", getTitle())
            .append("reimbType", getReimbType())
            .append("departureCity", getDepartureCity())
            .append("destinationCity", getDestinationCity())
            .append("startDate", getStartDate())
            .append("endDate", getEndDate())
            .append("days", getDays())
            .append("reason", getReason())
            .append("projectName", getProjectName())
            .append("projectCode", getProjectCode())
            .append("bankAccountName", getBankAccountName())
            .append("bankName", getBankName())
            .append("paySysBankCode", getPaySysBankCode())
            .append("bankCardNo", getBankCardNo())
            .append("loanAmount", getLoanAmount())
            .append("receiptTotalAmount", getReceiptTotalAmount())
            .append("reimburseAmount", getReimburseAmount())
            .append("subsidyAmount", getSubsidyAmount())
            .append("totalAmount", getTotalAmount())
            .append("validationStatus", getValidationStatus())
            .append("reimburseValidationStatus", getReimburseValidationStatus())
            .append("subsidyValidationStatus", getSubsidyValidationStatus())
            .append("maxReimburseAmount", getMaxReimburseAmount())
            .append("maxSubsidyAmount", getMaxSubsidyAmount())
            .append("validationDetail", getValidationDetail())
            .append("hasUnverifiedReceipt", getHasUnverifiedReceipt())
            .append("needMailReceipt", getNeedMailReceipt())
            .append("unverifiedReceiptIds", getUnverifiedReceiptIds())
            .append("dataSource", getDataSource())
            .append("settlementId", getSettlementId())
            .append("status", getStatus())
            .append("submitTime", getSubmitTime())
            .append("approveTime", getApproveTime())
            .append("approverId", getApproverId())
            .append("approveRemark", getApproveRemark())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("delFlag", getDelFlag())
            .append("remark", getRemark())
            .toString();
    }
}
