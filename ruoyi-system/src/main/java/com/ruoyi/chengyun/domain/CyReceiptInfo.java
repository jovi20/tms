package com.ruoyi.chengyun.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 票据信息对象 t_cy_receipt_info
 * 
 * @author ruoyi
 */
public class CyReceiptInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    public static final String DATA_SOURCE_EMPLOYEE = "员工";

    public static final String DATA_SOURCE_PAPER = "线下纸质";

    /** 主键ID */
    private String id;

    /** 公司ID */
    @Excel(name = "公司ID")
    private String companyId;

    /** 员工ID */
    @Excel(name = "员工ID")
    private String employeeId;

    /** 员工姓名 */
    @Excel(name = "员工姓名")
    private String employeeName;

    /** 企业名称 */
    @Excel(name = "企业名称")
    private String companyName;

    /** 数据来源：员工-员工端上传，线下纸质-管理端纸质上传 */
    @Excel(name = "数据来源")
    private String dataSource;

    /** 票据类型（字典：cy_receipt_type） */
    @Excel(name = "票据类型")
    private String receiptType;

    /** 票据分类（字典：cy_receipt_category） */
    @Excel(name = "票据分类")
    private String receiptCategory;

    /** 票据行业（1住宿 3交通 2其他） */
    @Excel(name = "票据行业", readConverterExp = "1=住宿,3=交通,2=其他")
    private String receiptIndustry;

    /** 验证状态（0未验证 1已验证 2验证失败 3收到纸质票） */
    @Excel(name = "验证状态", readConverterExp = "0=未验证,1=已验证,2=验证失败,3=收到纸质票")
    private String verifyStatus;

    /** 验真时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date verifyTime;

    /** 邮寄状态（0未邮寄 1已邮寄） */
    @Excel(name = "邮寄状态", readConverterExp = "0=未邮寄,1=已邮寄")
    private String mailStatus;

    /** 使用状态（0待报销 1已报销 2异常票据） */
    @Excel(name = "使用状态", readConverterExp = "0=待报销,1=已报销,2=异常票据")
    private String useStatus;

    /** 发票代码 */
    @Excel(name = "发票代码")
    private String invoiceCode;

    /** 发票号码（唯一标识） */
    @Excel(name = "发票号码")
    private String invoiceNumber;

    /** 开票日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "开票日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date invoiceDate;

    /** 金额 */
    @Excel(name = "金额")
    private BigDecimal amount;

    /** 税额 */
    @Excel(name = "税额")
    private BigDecimal taxAmount;

    /** 价税合计 */
    @Excel(name = "价税合计")
    private BigDecimal totalAmount;

    /** 销方名称 */
    @Excel(name = "销方名称")
    private String sellerName;

    /** 购方名称 */
    @Excel(name = "购方名称")
    private String buyerName;

    /** 发票地址 */
    @Excel(name = "发票地址")
    private String invoiceAddress;

    /** 票据图片URL */
    @Excel(name = "票据图片URL")
    private String imageUrl;

    /** OCR识别原始数据（JSON格式） */
    private String ocrData;

    /** 增值税发票明细（JSON格式数组） */
    private String detailList;

    /** 发票明细行数 */
    private Integer detailCount;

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

    public void setCompanyId(String companyId) 
    {
        this.companyId = companyId;
    }

    public String getCompanyId() 
    {
        return companyId;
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

    public void setCompanyName(String companyName)
    {
        this.companyName = companyName;
    }

    public String getCompanyName()
    {
        return companyName;
    }

    public void setDataSource(String dataSource)
    {
        this.dataSource = dataSource;
    }

    public String getDataSource()
    {
        return dataSource;
    }

    public void setReceiptType(String receiptType) 
    {
        this.receiptType = receiptType;
    }

    public String getReceiptType() 
    {
        return receiptType;
    }

    public void setReceiptCategory(String receiptCategory) 
    {
        this.receiptCategory = receiptCategory;
    }

    public String getReceiptCategory() 
    {
        return receiptCategory;
    }

    public void setReceiptIndustry(String receiptIndustry) 
    {
        this.receiptIndustry = receiptIndustry;
    }

    public String getReceiptIndustry() 
    {
        return receiptIndustry;
    }

    public void setVerifyStatus(String verifyStatus) 
    {
        this.verifyStatus = verifyStatus;
    }

    public String getVerifyStatus() 
    {
        return verifyStatus;
    }

    public void setVerifyTime(Date verifyTime)
    {
        this.verifyTime = verifyTime;
    }

    public Date getVerifyTime()
    {
        return verifyTime;
    }

    public void setMailStatus(String mailStatus) 
    {
        this.mailStatus = mailStatus;
    }

    public String getMailStatus() 
    {
        return mailStatus;
    }

    public void setUseStatus(String useStatus) 
    {
        this.useStatus = useStatus;
    }

    public String getUseStatus() 
    {
        return useStatus;
    }

    public void setInvoiceCode(String invoiceCode) 
    {
        this.invoiceCode = invoiceCode;
    }

    public String getInvoiceCode() 
    {
        return invoiceCode;
    }

    public void setInvoiceNumber(String invoiceNumber) 
    {
        this.invoiceNumber = invoiceNumber;
    }

    public String getInvoiceNumber() 
    {
        return invoiceNumber;
    }

    public void setInvoiceDate(Date invoiceDate) 
    {
        this.invoiceDate = invoiceDate;
    }

    public Date getInvoiceDate() 
    {
        return invoiceDate;
    }

    public void setAmount(BigDecimal amount) 
    {
        this.amount = amount;
    }

    public BigDecimal getAmount() 
    {
        return amount;
    }

    public void setTaxAmount(BigDecimal taxAmount) 
    {
        this.taxAmount = taxAmount;
    }

    public BigDecimal getTaxAmount() 
    {
        return taxAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) 
    {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getTotalAmount() 
    {
        return totalAmount;
    }

    public void setSellerName(String sellerName) 
    {
        this.sellerName = sellerName;
    }

    public String getSellerName() 
    {
        return sellerName;
    }

    public void setBuyerName(String buyerName) 
    {
        this.buyerName = buyerName;
    }

    public String getBuyerName() 
    {
        return buyerName;
    }

    public void setInvoiceAddress(String invoiceAddress) 
    {
        this.invoiceAddress = invoiceAddress;
    }

    public String getInvoiceAddress() 
    {
        return invoiceAddress;
    }

    public void setImageUrl(String imageUrl) 
    {
        this.imageUrl = imageUrl;
    }

    public String getImageUrl() 
    {
        return imageUrl;
    }

    public void setOcrData(String ocrData) 
    {
        this.ocrData = ocrData;
    }

    public String getOcrData() 
    {
        return ocrData;
    }

    public void setDetailList(String detailList) 
    {
        this.detailList = detailList;
    }

    public String getDetailList() 
    {
        return detailList;
    }

    public void setDetailCount(Integer detailCount) 
    {
        this.detailCount = detailCount;
    }

    public Integer getDetailCount() 
    {
        return detailCount;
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
            .append("companyId", getCompanyId())
            .append("employeeId", getEmployeeId())
            .append("employeeName", getEmployeeName())
            .append("companyName", getCompanyName())
            .append("dataSource", getDataSource())
            .append("receiptType", getReceiptType())
            .append("receiptCategory", getReceiptCategory())
            .append("verifyStatus", getVerifyStatus())
            .append("verifyTime", getVerifyTime())
            .append("mailStatus", getMailStatus())
            .append("useStatus", getUseStatus())
            .append("invoiceCode", getInvoiceCode())
            .append("invoiceNumber", getInvoiceNumber())
            .append("invoiceDate", getInvoiceDate())
            .append("amount", getAmount())
            .append("taxAmount", getTaxAmount())
            .append("totalAmount", getTotalAmount())
            .append("sellerName", getSellerName())
            .append("buyerName", getBuyerName())
            .append("invoiceAddress", getInvoiceAddress())
            .append("imageUrl", getImageUrl())
            .append("ocrData", getOcrData())
            .append("detailList", getDetailList())
            .append("detailCount", getDetailCount())
            .append("status", getStatus())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
