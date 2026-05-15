package com.ruoyi.chengyun.service;

import com.ruoyi.chengyun.domain.MobileAuthSession;
import com.ruoyi.common.core.domain.AjaxResult;

public interface IMobileEmployeeAuthService
{
    public AjaxResult login(String mobile, String employeeName, String password);

    public AjaxResult resetPassword(String token, String oldPassword, String newPassword);

    public AjaxResult me(String token);

    public void logout(String token);

    public MobileAuthSession validateToken(String token);
}
