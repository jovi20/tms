package com.ruoyi.web.controller.client;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.apache.shiro.crypto.hash.Md5Hash;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import com.ruoyi.chengyun.domain.ClientCompanyAccount;
import com.ruoyi.chengyun.domain.ClientCompanyConfig;
import com.ruoyi.chengyun.mapper.ClientCompanyAccountMapper;
import com.ruoyi.chengyun.mapper.ClientCompanyConfigMapper;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.StringUtils;

/**
 * 客户端登录Controller
 */
@Anonymous
@Controller
@RequestMapping("/client")
public class ClientLoginController extends BaseController
{
    public static final String CLIENT_ACCOUNT_SESSION = "CLIENT_ACCOUNT";
    public static final String CLIENT_COMPANY_SESSION = "CLIENT_COMPANY";

    @Autowired
    private ClientCompanyAccountMapper companyAccountMapper;

    @Autowired
    private ClientCompanyConfigMapper companyConfigMapper;

    @GetMapping({ "", "/", "/index" })
    public String index(HttpServletRequest request, ModelMap mmap)
    {
        ClientCompanyAccount account = getClientAccount(request);
        ClientCompanyConfig company = getClientCompany(request);
        if (account == null || company == null)
        {
            return "redirect:/client/login";
        }
        mmap.put("account", account);
        mmap.put("company", company);
        return "client/index";
    }

    @GetMapping("/login")
    public String login(HttpServletRequest request)
    {
        if (getClientAccount(request) != null && getClientCompany(request) != null)
        {
            return "redirect:/client/index";
        }
        return "client/login";
    }

    @PostMapping("/login")
    @ResponseBody
    public AjaxResult ajaxLogin(String username, String password, HttpServletRequest request)
    {
        if (StringUtils.isEmpty(username) || StringUtils.isEmpty(password))
        {
            return AjaxResult.error("账号和密码不能为空");
        }

        ClientCompanyAccount account = companyAccountMapper.selectByLoginName(username);
        if (account == null || "1".equals(account.getStatus()))
        {
            return AjaxResult.error("账号不存在或已停用");
        }

        String encrypted = new Md5Hash(account.getLoginName() + password + account.getSalt()).toHex();
        if (!encrypted.equals(account.getPassword()))
        {
            return AjaxResult.error("账号或密码错误");
        }

        ClientCompanyConfig company = companyConfigMapper.selectByCompanyId(account.getCompanyId());
        if (company == null || "1".equals(company.getStatus()))
        {
            return AjaxResult.error("企业未配置或已停用");
        }

        HttpSession session = request.getSession(true);
        session.setAttribute(CLIENT_ACCOUNT_SESSION, account);
        session.setAttribute(CLIENT_COMPANY_SESSION, company);
        return AjaxResult.success("登录成功");
    }

    @GetMapping("/logout")
    public String logout(HttpServletRequest request)
    {
        HttpSession session = request.getSession(false);
        if (session != null)
        {
            session.removeAttribute(CLIENT_ACCOUNT_SESSION);
            session.removeAttribute(CLIENT_COMPANY_SESSION);
        }
        return "redirect:/client/login";
    }

    private ClientCompanyAccount getClientAccount(HttpServletRequest request)
    {
        HttpSession session = request.getSession(false);
        return session == null ? null : (ClientCompanyAccount) session.getAttribute(CLIENT_ACCOUNT_SESSION);
    }

    private ClientCompanyConfig getClientCompany(HttpServletRequest request)
    {
        HttpSession session = request.getSession(false);
        return session == null ? null : (ClientCompanyConfig) session.getAttribute(CLIENT_COMPANY_SESSION);
    }

    public static ClientCompanyAccount currentClientAccount(HttpServletRequest request)
    {
        HttpSession session = request.getSession(false);
        return session == null ? null : (ClientCompanyAccount) session.getAttribute(CLIENT_ACCOUNT_SESSION);
    }

    public static ClientCompanyConfig currentClientCompany(HttpServletRequest request)
    {
        HttpSession session = request.getSession(false);
        return session == null ? null : (ClientCompanyConfig) session.getAttribute(CLIENT_COMPANY_SESSION);
    }
}
