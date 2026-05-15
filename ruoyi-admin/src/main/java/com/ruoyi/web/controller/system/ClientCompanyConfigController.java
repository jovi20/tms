package com.ruoyi.web.controller.system;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import com.ruoyi.chengyun.domain.ClientCompanyAccount;
import com.ruoyi.chengyun.domain.ClientCompanyConfig;
import com.ruoyi.chengyun.domain.CyCompanyInfoBasic;
import com.ruoyi.chengyun.mapper.ClientCompanyAccountMapper;
import com.ruoyi.chengyun.mapper.ClientCompanyConfigMapper;
import com.ruoyi.chengyun.service.ICyCompanyInfoBasicService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.framework.shiro.service.SysPasswordService;

/**
 * 客户端企业配置Controller
 */
@Controller
@RequestMapping("/system/companyConfig")
public class ClientCompanyConfigController extends BaseController
{
    private String prefix = "system/companyConfig";

    @Autowired
    private ICyCompanyInfoBasicService companyInfoService;

    @Autowired
    private ClientCompanyConfigMapper companyConfigMapper;

    @Autowired
    private ClientCompanyAccountMapper companyAccountMapper;

    @Autowired
    private SysPasswordService passwordService;

    @GetMapping()
    public String companyConfig()
    {
        return prefix + "/companyConfig";
    }

    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(CyCompanyInfoBasic company)
    {
        startPage();
        List<CyCompanyInfoBasic> list = companyInfoService.selectCyCompanyInfoBasicList(company);
        for (CyCompanyInfoBasic item : list)
        {
            ClientCompanyConfig cfg = companyConfigMapper.selectByCompanyId(item.getId());
            item.setIsConfigured(cfg != null);
            if (cfg != null)
            {
                item.getParams().put("taxRate", cfg.getTaxRate());
                item.getParams().put("createFieldSummary", buildCreateFieldSummary(cfg));
            }
            else
            {
                item.getParams().put("createFieldSummary", "未展示");
            }
        }
        return getDataTable(list);
    }

    @PostMapping("/accountList")
    @ResponseBody
    public TableDataInfo accountList(ClientCompanyAccount account)
    {
        startPage();
        return getDataTable(companyAccountMapper.selectList(account));
    }

    @Log(title = "企业配置", businessType = BusinessType.INSERT)
    @PostMapping("/addAccount")
    @ResponseBody
    public AjaxResult addAccount(ClientCompanyAccount account)
    {
        if (StringUtils.isEmpty(account.getCompanyId()))
        {
            return AjaxResult.error("企业ID不能为空");
        }
        if (StringUtils.isEmpty(account.getLoginName()) || StringUtils.isEmpty(account.getPassword()))
        {
            return AjaxResult.error("登录账号和密码不能为空");
        }
        if (companyAccountMapper.selectByLoginName(account.getLoginName()) != null)
        {
            return AjaxResult.error("登录账号已存在");
        }
        if (StringUtils.isEmpty(account.getEmail()))
        {
            return AjaxResult.error("通知邮箱不能为空");
        }
        if (!isValidEmail(account.getEmail()))
        {
            return AjaxResult.error("邮箱格式不正确");
        }

        ClientCompanyConfig config = ensureCompanyConfig(account.getCompanyId());
        account.setId(IdUtils.fastSimpleUUID());
        account.setConfigId(config.getId());
        account.setSalt(IdUtils.fastSimpleUUID().substring(0, 6));
        account.setPassword(passwordService.encryptPassword(account.getLoginName(), account.getPassword(), account.getSalt()));
        account.setStatus(StringUtils.isEmpty(account.getStatus()) ? "0" : account.getStatus());
        account.setCreateBy(getLoginName());
        return toAjax(companyAccountMapper.insert(account));
    }

    @Log(title = "企业配置", businessType = BusinessType.UPDATE)
    @PostMapping("/resetPassword")
    @ResponseBody
    public AjaxResult resetPassword(@RequestParam String id, @RequestParam String password)
    {
        ClientCompanyAccount account = companyAccountMapper.selectById(id);
        if (account == null)
        {
            return AjaxResult.error("账号不存在");
        }
        account.setSalt(IdUtils.fastSimpleUUID().substring(0, 6));
        account.setPassword(passwordService.encryptPassword(account.getLoginName(), password, account.getSalt()));
        account.setUpdateBy(getLoginName());
        return toAjax(companyAccountMapper.update(account));
    }

    @Log(title = "企业配置", businessType = BusinessType.UPDATE)
    @PostMapping("/changeStatus")
    @ResponseBody
    public AjaxResult changeStatus(ClientCompanyAccount account)
    {
        account.setUpdateBy(getLoginName());
        return toAjax(companyAccountMapper.update(account));
    }

    @Log(title = "企业配置-登录账号邮箱", businessType = BusinessType.UPDATE)
    @PostMapping("/updateAccountEmail")
    @ResponseBody
    public AjaxResult updateAccountEmail(@RequestParam String id, @RequestParam String email)
    {
        ClientCompanyAccount account = companyAccountMapper.selectById(id);
        if (account == null)
        {
            return AjaxResult.error("账号不存在");
        }
        if (StringUtils.isEmpty(email))
        {
            return AjaxResult.error("通知邮箱不能为空");
        }
        if (!isValidEmail(email))
        {
            return AjaxResult.error("邮箱格式不正确");
        }
        account.setEmail(email);
        account.setUpdateBy(getLoginName());
        return toAjax(companyAccountMapper.update(account));
    }

    @Log(title = "企业配置", businessType = BusinessType.DELETE)
    @PostMapping("/removeAccount/{id}")
    @ResponseBody
    public AjaxResult removeAccount(@PathVariable String id)
    {
        return toAjax(companyAccountMapper.deleteById(id));
    }

    @PostMapping("/getTaxRate")
    @ResponseBody
    public AjaxResult getTaxRate(@RequestParam String companyId)
    {
        ClientCompanyConfig config = companyConfigMapper.selectByCompanyId(companyId);
        if (config == null)
        {
            return AjaxResult.success();
        }
        AjaxResult result = AjaxResult.success();
        result.put("taxRate", config.getTaxRate());
        return result;
    }

    @Log(title = "企业配置-税率", businessType = BusinessType.UPDATE)
    @PostMapping("/saveTaxRate")
    @ResponseBody
    public AjaxResult saveTaxRate(@RequestParam String companyId, @RequestParam BigDecimal taxRate)
    {
        if (taxRate != null && (taxRate.compareTo(BigDecimal.ZERO) < 0 || taxRate.compareTo(new BigDecimal("100")) > 0))
        {
            return AjaxResult.error("税率必须在0-100之间");
        }
        ClientCompanyConfig config = ensureCompanyConfig(companyId);
        config.setTaxRate(taxRate);
        config.setUpdateBy(getLoginName());
        return toAjax(companyConfigMapper.update(config));
    }

    @PostMapping("/getCreateFields")
    @ResponseBody
    public AjaxResult getCreateFields(@RequestParam String companyId)
    {
        ClientCompanyConfig config = companyConfigMapper.selectByCompanyId(companyId);
        AjaxResult result = AjaxResult.success();
        result.put("showProjectName", isEnabled(config == null ? null : config.getShowProjectName()));
        result.put("showProjectCode", isEnabled(config == null ? null : config.getShowProjectCode()));
        result.put("showLoanAmount", isEnabled(config == null ? null : config.getShowLoanAmount()));
        return result;
    }

    @Log(title = "企业配置-新建报销字段", businessType = BusinessType.UPDATE)
    @PostMapping("/saveCreateFields")
    @ResponseBody
    public AjaxResult saveCreateFields(@RequestParam String companyId,
                                       @RequestParam(required = false) String showProjectName,
                                       @RequestParam(required = false) String showProjectCode,
                                       @RequestParam(required = false) String showLoanAmount)
    {
        ClientCompanyConfig config = ensureCompanyConfig(companyId);
        config.setShowProjectName(normalizeSwitch(showProjectName));
        config.setShowProjectCode(normalizeSwitch(showProjectCode));
        config.setShowLoanAmount(normalizeSwitch(showLoanAmount));
        config.setUpdateBy(getLoginName());
        return toAjax(companyConfigMapper.update(config));
    }

    private ClientCompanyConfig ensureCompanyConfig(String companyId)
    {
        ClientCompanyConfig config = companyConfigMapper.selectByCompanyId(companyId);
        CyCompanyInfoBasic company = companyInfoService.selectCompanyById(companyId);
        if (company == null)
        {
            throw new RuntimeException("未找到企业信息");
        }
        if (config == null)
        {
            config = new ClientCompanyConfig();
            config.setId(IdUtils.fastSimpleUUID());
            config.setCompanyId(company.getId());
            config.setCompanyName(company.getCompanyName());
            config.setSubjectName(company.getSubjectName());
            config.setShowProjectName("0");
            config.setShowProjectCode("0");
            config.setShowLoanAmount("0");
            config.setStatus("0");
            config.setCreateBy(getLoginName());
            companyConfigMapper.insert(config);
        }
        else
        {
            config.setCompanyName(company.getCompanyName());
            config.setSubjectName(company.getSubjectName());
            config.setUpdateBy(getLoginName());
            companyConfigMapper.update(config);
        }
        return config;
    }

    private String normalizeSwitch(String value)
    {
        return "1".equals(value) || "on".equalsIgnoreCase(value) || "true".equalsIgnoreCase(value) ? "1" : "0";
    }

    private boolean isEnabled(String value)
    {
        return "1".equals(value);
    }

    private boolean isValidEmail(String email)
    {
        return email != null && email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    }

    private String buildCreateFieldSummary(ClientCompanyConfig config)
    {
        StringBuilder summary = new StringBuilder();
        if (isEnabled(config.getShowProjectName()))
        {
            summary.append("项目名称");
        }
        if (isEnabled(config.getShowProjectCode()))
        {
            if (summary.length() > 0)
            {
                summary.append("、");
            }
            summary.append("项目编号");
        }
        if (isEnabled(config.getShowLoanAmount()))
        {
            if (summary.length() > 0)
            {
                summary.append("、");
            }
            summary.append("借款金额");
        }
        return summary.length() > 0 ? summary.toString() : "未展示";
    }
}
