package com.ruoyi.web.controller.client;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
 * 企业端配置页面
 */
@Anonymous
@Controller
@RequestMapping("/client/companyConfig")
public class ClientCompanyConfigPageController extends BaseController
{
    @Autowired
    private ClientCompanyConfigMapper companyConfigMapper;

    @Autowired
    private ClientCompanyAccountMapper companyAccountMapper;

    @GetMapping()
    public String index(HttpServletRequest request, ModelMap mmap)
    {
        ClientCompanyAccount account = ClientLoginController.currentClientAccount(request);
        ClientCompanyConfig company = ClientLoginController.currentClientCompany(request);
        if (account == null || company == null)
        {
            return "redirect:/client/login";
        }
        mmap.put("account", account);
        mmap.put("company", normalizeConfig(company));
        return "client/company-config";
    }

    @PostMapping("/save")
    @ResponseBody
    public AjaxResult save(@RequestParam(required = false) String showProjectName,
                           @RequestParam(required = false) String showProjectCode,
                           @RequestParam(required = false) String showLoanAmount,
                           @RequestParam(required = false) String email,
                           HttpServletRequest request)
    {
        ClientCompanyAccount account = ClientLoginController.currentClientAccount(request);
        ClientCompanyConfig company = ClientLoginController.currentClientCompany(request);
        if (account == null || company == null)
        {
            return AjaxResult.error("登录已失效，请重新登录");
        }

        ClientCompanyConfig config = companyConfigMapper.selectByCompanyId(company.getCompanyId());
        if (config == null)
        {
            return AjaxResult.error("企业配置不存在");
        }
        if (StringUtils.isEmpty(email))
        {
            return AjaxResult.error("通知邮箱不能为空");
        }
        if (!isValidEmail(email))
        {
            return AjaxResult.error("邮箱格式不正确");
        }

        config.setShowProjectName(normalizeSwitch(showProjectName));
        config.setShowProjectCode(normalizeSwitch(showProjectCode));
        config.setShowLoanAmount(normalizeSwitch(showLoanAmount));
        config.setUpdateBy(account.getLoginName());
        companyConfigMapper.update(config);

        ClientCompanyAccount accountUpdate = companyAccountMapper.selectById(account.getId());
        if (accountUpdate == null)
        {
            return AjaxResult.error("登录账号不存在");
        }
        accountUpdate.setEmail(email);
        accountUpdate.setUpdateBy(account.getLoginName());
        companyAccountMapper.update(accountUpdate);

        ClientCompanyConfig refreshed = companyConfigMapper.selectByCompanyId(company.getCompanyId());
        ClientCompanyAccount refreshedAccount = companyAccountMapper.selectById(account.getId());
        HttpSession session = request.getSession(false);
        if (session != null)
        {
            session.setAttribute(ClientLoginController.CLIENT_COMPANY_SESSION, normalizeConfig(refreshed));
            session.setAttribute(ClientLoginController.CLIENT_ACCOUNT_SESSION, refreshedAccount);
        }
        return AjaxResult.success("保存成功");
    }

    private ClientCompanyConfig normalizeConfig(ClientCompanyConfig config)
    {
        if (config == null)
        {
            return null;
        }
        if (!"1".equals(config.getShowProjectName()))
        {
            config.setShowProjectName("0");
        }
        if (!"1".equals(config.getShowProjectCode()))
        {
            config.setShowProjectCode("0");
        }
        if (!"1".equals(config.getShowLoanAmount()))
        {
            config.setShowLoanAmount("0");
        }
        return config;
    }

    private String normalizeSwitch(String value)
    {
        return "1".equals(value) || "on".equalsIgnoreCase(value) || "true".equalsIgnoreCase(value) ? "1" : "0";
    }

    private boolean isValidEmail(String email)
    {
        return email != null && email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    }
}
