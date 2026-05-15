package com.ruoyi.web.controller.mobile;

import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import com.ruoyi.chengyun.service.IMobileEmployeeAuthService;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;

@Controller
@Anonymous
@RequestMapping("/mobile/auth")
public class MobileAuthController extends BaseController
{
    @Autowired
    private IMobileEmployeeAuthService mobileEmployeeAuthService;

    @PostMapping("/login")
    @ResponseBody
    public AjaxResult login(@RequestBody Map<String, Object> params)
    {
        String mobile = stringValue(params.get("mobile"));
        String employeeName = stringValue(params.get("employeeName"));
        String password = stringValue(params.get("password"));
        return mobileEmployeeAuthService.login(mobile, employeeName, password);
    }

    @PostMapping("/resetPassword")
    @ResponseBody
    public AjaxResult resetPassword(@RequestHeader(value = "X-Mobile-Token", required = false) String token,
                                    @RequestBody Map<String, Object> params)
    {
        String requestToken = stringValue(params.get("token"));
        String oldPassword = stringValue(params.get("oldPassword"));
        String newPassword = stringValue(params.get("newPassword"));
        return mobileEmployeeAuthService.resetPassword(token != null ? token : requestToken, oldPassword, newPassword);
    }

    @GetMapping("/me")
    @ResponseBody
    public AjaxResult me(HttpServletRequest request)
    {
        return mobileEmployeeAuthService.me(readToken(request));
    }

    @PostMapping("/logout")
    @ResponseBody
    public AjaxResult logout(HttpServletRequest request)
    {
        mobileEmployeeAuthService.logout(readToken(request));
        return AjaxResult.success();
    }

    private String readToken(HttpServletRequest request)
    {
        String token = request.getHeader("X-Mobile-Token");
        if (token == null)
        {
            token = request.getHeader("Authorization");
        }
        return token;
    }

    private String stringValue(Object value)
    {
        return value == null ? null : String.valueOf(value);
    }
}
