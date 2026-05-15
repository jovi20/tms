package com.ruoyi.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 百望云配置类
 * 
 * @author ruoyi
 */
@Component
@ConfigurationProperties(prefix = "baiwang")
public class BaiwangConfig
{
    /** API基础地址 */
    private String baseUrl;
    
    /** AppKey(client_id) */
    private String appKey;
    
    /** AppSecret(client_secret) */
    private String appSecret;
    
    /** 百望云用户名 */
    private String username;
    
    /** 百望云密码(明文) */
    private String password;
    
    /** 盐值(用于密码加密) */
    private String salt;
    
    /** 企业授权码(第三方应用必填,企业内部应用可不填) */
    private String orgAuthCode;
    
    /** Token(用于授权检查,可自动刷新) */
    private String token;
    
    /** 登录接口路径 */
    private String loginUrl;
    
    /** Token过期时间(秒),默认7200秒(2小时) */
    private Integer tokenExpire = 7200;
    
    /** 超时时间(毫秒) */
    private Integer timeout = 30000;

    public String getBaseUrl()
    {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl)
    {
        this.baseUrl = baseUrl;
    }

    public String getAppKey()
    {
        return appKey;
    }

    public void setAppKey(String appKey)
    {
        this.appKey = appKey;
    }

    public String getAppSecret()
    {
        return appSecret;
    }

    public void setAppSecret(String appSecret)
    {
        this.appSecret = appSecret;
    }

    public String getUsername()
    {
        return username;
    }

    public void setUsername(String username)
    {
        this.username = username;
    }

    public String getPassword()
    {
        return password;
    }

    public void setPassword(String password)
    {
        this.password = password;
    }

    public String getSalt()
    {
        return salt;
    }

    public void setSalt(String salt)
    {
        this.salt = salt;
    }

    public String getOrgAuthCode()
    {
        return orgAuthCode;
    }

    public void setOrgAuthCode(String orgAuthCode)
    {
        this.orgAuthCode = orgAuthCode;
    }

    public String getToken()
    {
        return token;
    }

    public void setToken(String token)
    {
        this.token = token;
    }

    public String getLoginUrl()
    {
        return loginUrl;
    }

    public void setLoginUrl(String loginUrl)
    {
        this.loginUrl = loginUrl;
    }

    public Integer getTokenExpire()
    {
        return tokenExpire;
    }

    public void setTokenExpire(Integer tokenExpire)
    {
        this.tokenExpire = tokenExpire;
    }

    public Integer getTimeout()
    {
        return timeout;
    }

    public void setTimeout(Integer timeout)
    {
        this.timeout = timeout;
    }
}
