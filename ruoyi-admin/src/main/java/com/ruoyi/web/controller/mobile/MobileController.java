package com.ruoyi.web.controller.mobile;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.chengyun.domain.CyMemberInfoBasic;
import com.ruoyi.chengyun.domain.CyCompanyInfoBasic;
import com.ruoyi.chengyun.domain.CyMemberBankInfo;
import com.ruoyi.chengyun.domain.CyBankBranchMatch;
import com.ruoyi.chengyun.service.ICyMemberInfoBasicService;
import com.ruoyi.chengyun.service.ICyCompanyInfoBasicService;
import com.ruoyi.chengyun.service.ICyEmployeeInfoService;
import com.ruoyi.chengyun.service.ICyMemberBankInfoService;
import com.ruoyi.chengyun.service.ICyBankBranchService;
import com.ruoyi.common.utils.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 移动端页面控制器
 * 
 * @author ruoyi
 */
@Controller
@RequestMapping("/mobile")
public class MobileController extends BaseController
{
    @Autowired
    private ICyMemberInfoBasicService memberInfoService;

    @Autowired
    private ICyCompanyInfoBasicService companyInfoService;

    @Autowired
    private ICyMemberBankInfoService memberBankInfoService;

    @Autowired
    private ICyEmployeeInfoService employeeInfoService;

    @Autowired
    private ICyBankBranchService bankBranchService;

    @Anonymous
    @GetMapping("/app-login")
    public String appLogin()
    {
        return "mobile/app-login";
    }

    @Anonymous
    @GetMapping("/app-reset-password")
    public String appResetPassword()
    {
        return "mobile/app-reset-password";
    }

    /**
     * 移动端首页
     */
    @Anonymous
    @GetMapping("/index")
    public String index(@RequestParam(value = "memberId", required = false) String memberId, ModelMap mmap)
    {
        // 如果传入了memberId，则查询人员信息
        if (StringUtils.isNotEmpty(memberId))
        {
            CyMemberInfoBasic member = memberInfoService.selectMemberByMemberId(memberId);
            if (member != null)
            {
                mmap.put("memberName", member.getName());
                mmap.put("memberId", member.getId());  // 传递员工ID给前端
                
                // 查询公司信息
                if (StringUtils.isNotEmpty(member.getBelongCompanyId()))
                {
                    CyCompanyInfoBasic company = companyInfoService.selectCompanyById(member.getBelongCompanyId());
                    if (company != null)
                    {
                        mmap.put("companyName", company.getCompanyName());
                    }
                }
            }
        }
        
        return "mobile/index";
    }

    /**
     * 上传票据页面
     */
    @Anonymous
    @GetMapping("/upload")
    public String upload(ModelMap mmap)
    {
        return "mobile/upload";
    }

    /**
     * 提交报销页面
     */
    @Anonymous
    @GetMapping("/submit")
    public String submit(ModelMap mmap)
    {
        return "mobile/submit";
    }

    /**
     * 新建差旅报销页面
     */
    @Anonymous
    @GetMapping("/travel-apply")
    public String travelApply(ModelMap mmap)
    {
        return "mobile/travel-apply";
    }

    /**
     * 编辑报销页面（重新提交）
     */
    @Anonymous
    @GetMapping("/reimb/edit")
    public String reimbEdit(ModelMap mmap)
    {
        return "mobile/travel-apply";
    }

    /**
     * 查看票价页面
     */
    @Anonymous
    @GetMapping("/price")
    public String price(ModelMap mmap)
    {
        return "mobile/price";
    }

    /**
     * 最近报销页面
     */
    @Anonymous
    @GetMapping("/recent")
    public String recent(ModelMap mmap)
    {
        return "mobile/recent";
    }

    /**
     * 票夹页面
     */
    @Anonymous
    @GetMapping("/ticket-wallet")
    public String ticketWallet(ModelMap mmap)
    {
        return "mobile/ticket-wallet";
    }

    /**
     * 我的页面
     */
    @Anonymous
    @GetMapping("/profile")
    public String profile(@RequestParam(value = "memberId", required = false) String memberId, ModelMap mmap)
    {
        // 如果传入了memberId，则查询人员信息
        if (StringUtils.isNotEmpty(memberId))
        {
            CyMemberInfoBasic member = memberInfoService.selectMemberByMemberId(memberId);
            if (member != null)
            {
                mmap.put("memberName", member.getName());
                mmap.put("memberId", member.getId());
                
                // 查询公司信息
                if (StringUtils.isNotEmpty(member.getBelongCompanyId()))
                {
                    CyCompanyInfoBasic company = companyInfoService.selectCompanyById(member.getBelongCompanyId());
                    if (company != null)
                    {
                        mmap.put("companyName", company.getCompanyName());
                    }
                }
            }
        }
        
        return "mobile/profile";
    }

    /**
     * 银行卡信息页面
     */
    @Anonymous
    @GetMapping("/bank-card")
    public String bankCard()
    {
        return "mobile/bank-card";
    }

    /**
     * 帮助与反馈页面
     */
    @Anonymous
    @GetMapping("/help-feedback")
    public String helpFeedback()
    {
        return "mobile/help-feedback";
    }

    /**
     * 获取用户信息API
     */
    @GetMapping("/userInfo")
    @ResponseBody
    public AjaxResult getUserInfo(@RequestParam(value = "employeeId", required = false) String employeeId)
    {
        try
        {
            if (StringUtils.isEmpty(employeeId))
            {
                return AjaxResult.error("员工ID不能为空");
            }
            
            CyMemberInfoBasic member = memberInfoService.selectMemberByMemberId(employeeId);
            if (member == null)
            {
                return AjaxResult.error("未找到员工信息");
            }
            
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("memberId", member.getId());
            userInfo.put("memberName", member.getName());

            CyMemberBankInfo bankInfo = memberBankInfoService.selectDefaultByMemberId(member.getId());
            if (bankInfo != null)
            {
                Map<String, Object> bankInfoMap = new HashMap<>();
                bankInfoMap.put("id", bankInfo.getId());
                bankInfoMap.put("accountName", bankInfo.getAccountName());
                bankInfoMap.put("bankName", bankInfo.getBankName());
                bankInfoMap.put("paySysBankCode", bankInfo.getPaySysBankCode());
                bankInfoMap.put("bankCardNo", bankInfo.getBankCardNo());
                userInfo.put("bankInfo", bankInfoMap);
            }
            
            // 查询公司信息
            CyCompanyInfoBasic company = null;
            if (StringUtils.isNotEmpty(member.getBelongCompanyId()))
            {
                company = companyInfoService.selectCompanyById(member.getBelongCompanyId());
                if (company != null)
                {
                    userInfo.put("companyId", company.getId());
                    userInfo.put("companyName", company.getCompanyName());
                    userInfo.put("subjectName", company.getSubjectName());
                }
            }
            userInfo.put("idCardNo", member.getIdCardNo());
            userInfo.put("departmentId", member.getDepartmentId());
            userInfo.put("departmentName", member.getDepartmentName());

            try
            {
                employeeInfoService.saveIfAbsent(member, company);
            }
            catch (Exception saveException)
            {
                logger.error("保存员工信息快照失败，employeeId={}", employeeId, saveException);
            }
            
            return AjaxResult.success(userInfo);
        }
        catch (Exception e)
        {
            logger.error("获取用户信息失败", e);
            return AjaxResult.error("获取用户信息失败：" + e.getMessage());
        }
    }

    @Anonymous
    @GetMapping("/bankCardInfo")
    @ResponseBody
    public AjaxResult getBankCardInfo(@RequestParam String memberId)
    {
        try
        {
            if (StringUtils.isEmpty(memberId))
            {
                return AjaxResult.error("员工ID不能为空");
            }

            CyMemberBankInfo bankInfo = memberBankInfoService.selectDefaultByMemberId(memberId);
            if (bankInfo == null)
            {
                return AjaxResult.success(new HashMap<>());
            }

            Map<String, Object> result = new HashMap<>();
            result.put("id", bankInfo.getId());
            result.put("memberId", bankInfo.getMemberId());
            result.put("accountName", bankInfo.getAccountName());
            result.put("bankName", bankInfo.getBankName());
            result.put("paySysBankCode", bankInfo.getPaySysBankCode());
            result.put("bankCardNo", bankInfo.getBankCardNo());
            return AjaxResult.success(result);
        }
        catch (Exception e)
        {
            logger.error("获取银行卡信息失败", e);
            return AjaxResult.error("获取银行卡信息失败：" + e.getMessage());
        }
    }

    @Anonymous
    @GetMapping("/bankCardInfo/recognize")
    @ResponseBody
    public AjaxResult recognizeBankCardInfo(@RequestParam String bankName)
    {
        try
        {
            if (StringUtils.isEmpty(bankName))
            {
                return AjaxResult.error("请输入开户银行");
            }

            CyBankBranchMatch match = bankBranchService.recognizePaySysBankCode(bankName);
            if (match == null || StringUtils.isEmpty(match.getPaySysBankCode()))
            {
                return AjaxResult.error("未找到开户行信息，请检查开户行是否有误或更换其他银行卡");
            }
            return AjaxResult.success(match);
        }
        catch (Exception e)
        {
            logger.error("识别联行号失败", e);
            return AjaxResult.error("识别联行号失败：" + e.getMessage());
        }
    }

    @Anonymous
    @GetMapping("/bankCardInfo/branches")
    @ResponseBody
    public AjaxResult listBankBranches(@RequestParam String keyword)
    {
        try
        {
            List<CyBankBranchMatch> branches = bankBranchService.listBankBranches(keyword, 10);
            return AjaxResult.success(branches);
        }
        catch (Exception e)
        {
            logger.error("查询开户行候选失败", e);
            return AjaxResult.error("查询开户行候选失败：" + e.getMessage());
        }
    }

    @Anonymous
    @PostMapping("/bankCardInfo/save")
    @ResponseBody
    public AjaxResult saveBankCardInfo(@RequestBody Map<String, Object> params)
    {
        try
        {
            String memberId = params.get("memberId") != null ? String.valueOf(params.get("memberId")) : null;
            String accountName = params.get("accountName") != null ? String.valueOf(params.get("accountName")) : null;
            String bankName = params.get("bankName") != null ? String.valueOf(params.get("bankName")) : null;
            String paySysBankCode = params.get("paySysBankCode") != null ? String.valueOf(params.get("paySysBankCode")) : null;
            String bankCardNo = params.get("bankCardNo") != null ? String.valueOf(params.get("bankCardNo")) : null;

            if (StringUtils.isEmpty(memberId))
            {
                return AjaxResult.error("员工ID不能为空");
            }
            if (StringUtils.isEmpty(accountName))
            {
                return AjaxResult.error("请输入账户名称");
            }
            if (StringUtils.isEmpty(bankName))
            {
                return AjaxResult.error("请输入开户银行");
            }
            if (StringUtils.isEmpty(paySysBankCode))
            {
                return AjaxResult.error("请选择开户行候选信息");
            }
            if (StringUtils.isEmpty(bankCardNo))
            {
                return AjaxResult.error("请输入银行卡号");
            }

            CyBankBranchMatch branchMatch = bankBranchService.matchBankBranch(bankName, paySysBankCode);
            if (branchMatch == null || StringUtils.isEmpty(branchMatch.getPaySysBankCode()))
            {
                return AjaxResult.error("未找到开户行信息，请检查开户行是否有误或更换其他银行卡");
            }

            CyMemberBankInfo bankInfo = new CyMemberBankInfo();
            bankInfo.setMemberId(memberId);
            bankInfo.setAccountName(accountName);
            bankInfo.setBankName(bankName);
            bankInfo.setPaySysBankCode(paySysBankCode);
            bankInfo.setBankCardNo(bankCardNo);
            bankInfo.setCreateBy(memberId);
            bankInfo.setUpdateBy(memberId);
            memberBankInfoService.saveOrUpdateDefault(bankInfo);
            return AjaxResult.success();
        }
        catch (Exception e)
        {
            logger.error("保存银行卡信息失败", e);
            return AjaxResult.error("保存银行卡信息失败：" + e.getMessage());
        }
    }
}
