package com.ruoyi.web.controller.client;

import java.util.ArrayList;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import com.ruoyi.chengyun.domain.BatchSettlement;
import com.ruoyi.chengyun.domain.BatchSettlementDetail;
import com.ruoyi.chengyun.domain.ClientCompanyAccount;
import com.ruoyi.chengyun.domain.ClientCompanyConfig;
import com.ruoyi.chengyun.service.IBatchSettlementService;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 企业端批次结算审核Controller
 */
@Anonymous
@Controller
@RequestMapping("/client/batchSettlement")
public class ClientBatchSettlementController extends BaseController
{
    @Autowired
    private IBatchSettlementService batchSettlementService;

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
        mmap.put("company", company);
        return "client/batch-settlement";
    }

    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(HttpServletRequest request)
    {
        ClientCompanyConfig company = ClientLoginController.currentClientCompany(request);
        if (company == null)
        {
            return getDataTable(new ArrayList<BatchSettlement>());
        }
        startPage();
        BatchSettlement query = new BatchSettlement();
        query.setCompanyId(company.getCompanyId());
        query.setStatus("created");
        return getDataTable(batchSettlementService.selectBatchSettlementList(query));
    }

    @PostMapping("/detailList")
    @ResponseBody
    public TableDataInfo detailList(@RequestParam String settlementId, HttpServletRequest request)
    {
        ClientCompanyConfig company = ClientLoginController.currentClientCompany(request);
        if (!canAccess(company, settlementId))
        {
            return getDataTable(new ArrayList<BatchSettlementDetail>());
        }
        startPage();
        BatchSettlementDetail query = new BatchSettlementDetail();
        query.setSettlementId(settlementId);
        return getDataTable(batchSettlementService.selectBatchSettlementDetailList(query));
    }

    @PostMapping("/audit")
    @ResponseBody
    public AjaxResult audit(@RequestParam String settlementId, @RequestParam String action,
                            @RequestParam(required = false) String auditRemark, HttpServletRequest request)
    {
        ClientCompanyAccount account = ClientLoginController.currentClientAccount(request);
        ClientCompanyConfig company = ClientLoginController.currentClientCompany(request);
        if (account == null || company == null)
        {
            return AjaxResult.error("请先登录");
        }
        if (!canAccess(company, settlementId))
        {
            return AjaxResult.error("结算单不存在");
        }
        return batchSettlementService.audit(settlementId, action, auditRemark, account.getLoginName(), account.getUserName());
    }

    private boolean canAccess(ClientCompanyConfig company, String settlementId)
    {
        if (company == null)
        {
            return false;
        }
        BatchSettlement settlement = batchSettlementService.selectBatchSettlementById(settlementId);
        return settlement != null && company.getCompanyId().equals(settlement.getCompanyId());
    }
}
