package com.ruoyi.common.utils;

import com.baiwang.bop.client.BopException;
import com.baiwang.bop.client.ILoginClient;
import com.baiwang.bop.request.impl.LoginRequest;

import com.baiwang.bop.client.impl.PostLogin;
import com.baiwang.bop.respose.entity.LoginResponse;
import com.ruoyi.common.config.BaiwangConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

/**
 * 百望云Token认证服务(使用SDK)
 * 
 * @author ruoyi
 */
@Component
public class BaiwangAuthService
{
    private static final Logger log = LoggerFactory.getLogger(BaiwangAuthService.class);
    
    @Autowired
    private BaiwangConfig baiwangConfig;
    
    /** Token缓存,key为appKey,value为TokenInfo */
    private static final ConcurrentHashMap<String, TokenInfo> tokenCache = new ConcurrentHashMap<>();
    
    /**
     * 获取有效的Token(如果过期则自动刷新)
     * 
     * @return 有效的Token
     */
    public String getValidToken()
    {
        String appKey = baiwangConfig.getAppKey();
        TokenInfo tokenInfo = tokenCache.get(appKey);
        
        // 检查Token是否有效
        if (tokenInfo != null && !tokenInfo.isExpired())
        {
            log.debug("使用缓存的Token");
            return tokenInfo.getToken();
        }
        
        // Token不存在或已过期,重新获取
        log.info("Token已过期或不存在,开始获取新Token");
        return refreshToken();
    }
    
    /**
     * 刷新Token
     * 
     * @return 新的Token
     */
    public synchronized String refreshToken()
    {
        log.info("begin 登陆----------");
        ILoginClient loginClient = new PostLogin(baiwangConfig.getLoginUrl());
        LoginRequest loginRequest = new LoginRequest();
        LoginResponse loginResponse = null;
        
        try {
            loginRequest.setAppkey(baiwangConfig.getAppKey());
            loginRequest.setAppSecret(baiwangConfig.getAppSecret());
            loginRequest.setUserName(baiwangConfig.getUsername());
            loginRequest.setPasswordMd5(baiwangConfig.getPassword());
            loginRequest.setUserSalt(baiwangConfig.getSalt());
            
            loginResponse = loginClient.login(loginRequest);
            
            log.info("expires_in: {}", loginResponse.getExpires_in());
            log.info("token_type: {}", loginResponse.getToken_type());
            log.info("scope: {}", loginResponse.getScope());
            log.info("refresh_token: {}", loginResponse.getRefresh_token());
            log.info("access_token: {}", loginResponse.getAccess_token());
            
            // 缓存Token
            String accessToken = loginResponse.getAccess_token();
            Long expiresIn = loginResponse.getExpires_in();
            String refreshToken = loginResponse.getRefresh_token();
            
            TokenInfo tokenInfo = new TokenInfo(accessToken, refreshToken,expiresIn != null ? expiresIn : baiwangConfig.getTokenExpire());
            tokenCache.put(baiwangConfig.getAppKey(), tokenInfo);
            
            // 同时更新配置中的token
            baiwangConfig.setToken(accessToken);
            
            log.info("成功获取Token,过期时间: {}秒", expiresIn);
            return accessToken;
            
        } catch (BopException e) {
            log.error("登录失败");
            log.error("错误码: {}", e.getErrCode());
            log.error("错误信息: {}", e.getErrMsg());
            log.error("异常消息: {}", e.getMessage());
            throw new RuntimeException("获取Token失败: " + e.getErrMsg());
        }
    }
    
    /**
     * Token信息内部类
     */
    private static class TokenInfo
    {
        private String accessToken;
        private String refreshToken;
        private long expireTime;  // 过期时间戳(毫秒)
        
        public TokenInfo(String accessToken, String refreshToken, Long expireSeconds)
        {
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
            // 提前5分钟过期,确保安全性
            this.expireTime = System.currentTimeMillis() + (expireSeconds - 300) * 1000L;
        }
        
        public String getAccessToken()
        {
            return accessToken;
        }
        
        public String getToken()
        {
            return accessToken;
        }
        
        public String getRefreshToken()
        {
            return refreshToken;
        }
        
        public boolean isExpired()
        {
            return System.currentTimeMillis() >= expireTime;
        }
    }
}
