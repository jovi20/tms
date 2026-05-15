package com.ruoyi.chengyun.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;

public class CyPaperReceiptUpload
{
    private String id;
    private String connectionId;
    private String managerUserId;
    private String managerUserName;
    private String receiptId;
    private String reimbApplicationId;
    private String status;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    private CyReceiptInfo receiptInfo;

    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public String getConnectionId()
    {
        return connectionId;
    }

    public void setConnectionId(String connectionId)
    {
        this.connectionId = connectionId;
    }

    public String getManagerUserId()
    {
        return managerUserId;
    }

    public void setManagerUserId(String managerUserId)
    {
        this.managerUserId = managerUserId;
    }

    public String getManagerUserName()
    {
        return managerUserName;
    }

    public void setManagerUserName(String managerUserName)
    {
        this.managerUserName = managerUserName;
    }

    public String getReceiptId()
    {
        return receiptId;
    }

    public void setReceiptId(String receiptId)
    {
        this.receiptId = receiptId;
    }

    public String getReimbApplicationId()
    {
        return reimbApplicationId;
    }

    public void setReimbApplicationId(String reimbApplicationId)
    {
        this.reimbApplicationId = reimbApplicationId;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public Date getCreateTime()
    {
        return createTime;
    }

    public void setCreateTime(Date createTime)
    {
        this.createTime = createTime;
    }

    public CyReceiptInfo getReceiptInfo()
    {
        return receiptInfo;
    }

    public void setReceiptInfo(CyReceiptInfo receiptInfo)
    {
        this.receiptInfo = receiptInfo;
    }
}
