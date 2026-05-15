package com.ruoyi.chengyun.domain;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 客户端企业登录账号
 */
public class ClientCompanyAccount extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private String id;
    private String configId;
    private String companyId;
    private String loginName;
    private String password;
    private String salt;
    private String userName;
    private String mobile;
    private String email;
    private String status;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getConfigId() { return configId; }
    public void setConfigId(String configId) { this.configId = configId; }
    public String getCompanyId() { return companyId; }
    public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getLoginName() { return loginName; }
    public void setLoginName(String loginName) { this.loginName = loginName; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getSalt() { return salt; }
    public void setSalt(String salt) { this.salt = salt; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
