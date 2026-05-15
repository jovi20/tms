package com.ruoyi.web.controller.client;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import com.alibaba.fastjson.JSONArray;
import javax.servlet.http.HttpServletRequest;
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
import com.ruoyi.chengyun.domain.CyReimbApplication;
import com.ruoyi.chengyun.domain.CyReimbCategoryDetail;
import com.ruoyi.chengyun.domain.CyReceiptInfo;
import com.ruoyi.chengyun.domain.CyReimbAttachment;
import com.ruoyi.chengyun.mapper.CyReimbCategoryDetailMapper;
import com.ruoyi.chengyun.mapper.CyReimbTripInfoMapper;
import com.ruoyi.chengyun.mapper.CyReceiptInfoMapper;
import com.ruoyi.chengyun.mapper.CyReimbAttachmentMapper;
import com.ruoyi.chengyun.domain.CyReimbTripInfo;
import com.ruoyi.chengyun.service.ICyReimbApplicationService;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;

/**
 * 企业端报销审批Controller
 */
@Anonymous
@Controller
@RequestMapping("/client/reimbApproval")
public class ClientReimbApprovalController extends BaseController
{
    @Autowired
    private ICyReimbApplicationService reimbApplicationService;

    @Autowired
    private CyReimbCategoryDetailMapper reimbCategoryDetailMapper;

    @Autowired
    private CyReimbTripInfoMapper reimbTripInfoMapper;

    @Autowired
    private CyReceiptInfoMapper receiptInfoMapper;

    @Autowired
    private CyReimbAttachmentMapper reimbAttachmentMapper;

    @GetMapping()
    public String approval(HttpServletRequest request, ModelMap mmap)
    {
        ClientCompanyAccount account = ClientLoginController.currentClientAccount(request);
        ClientCompanyConfig company = ClientLoginController.currentClientCompany(request);
        if (account == null || company == null)
        {
            return "redirect:/client/login";
        }
        mmap.put("account", account);
        mmap.put("company", company);
        return "client/reimb-approval";
    }

    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(HttpServletRequest request)
    {
        ClientCompanyConfig company = ClientLoginController.currentClientCompany(request);
        if (company == null)
        {
            return getDataTable(new java.util.ArrayList<CyReimbApplication>());
        }
        startPage();
        CyReimbApplication query = new CyReimbApplication();
        query.setCompanyId(company.getCompanyId());
        query.setStatus("approvedB");
        List<CyReimbApplication> list = reimbApplicationService.selectCyReimbApplicationList(query);
        return getDataTable(list);
    }

    @GetMapping("/detail")
    @ResponseBody
    public AjaxResult detail(@RequestParam String id, HttpServletRequest request)
    {
        ClientCompanyConfig company = ClientLoginController.currentClientCompany(request);
        if (company == null)
        {
            return AjaxResult.error("请先登录");
        }
        CyReimbApplication app = reimbApplicationService.selectCyReimbApplicationById(id);
        if (app == null || !company.getCompanyId().equals(app.getCompanyId()))
        {
            return AjaxResult.error("报销单不存在");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("id", app.getId());
        data.put("applicationNo", app.getApplicationNo());
        data.put("title", app.getTitle());
        data.put("employeeName", app.getEmployeeName());
        data.put("companyName", app.getCompanyName());
        data.put("reason", app.getReason());
        data.put("projectName", app.getProjectName());
        data.put("projectCode", app.getProjectCode());
        data.put("loanAmount", app.getLoanAmount());
        data.put("startDate", app.getStartDate());
        data.put("endDate", app.getEndDate());
        data.put("days", app.getDays());
        data.put("bankAccountName", app.getBankAccountName());
        data.put("bankName", app.getBankName());
        data.put("bankCardNo", app.getBankCardNo());
        data.put("receiptTotalAmount", app.getReceiptTotalAmount());
        data.put("reimburseAmount", app.getReimburseAmount());
        data.put("subsidyAmount", app.getSubsidyAmount());
        data.put("totalAmount", app.getTotalAmount());
        data.put("validationStatus", app.getValidationStatus());
        data.put("reimburseValidationStatus", app.getReimburseValidationStatus());
        data.put("subsidyValidationStatus", app.getSubsidyValidationStatus());
        data.put("status", app.getStatus());
        data.put("submitTime", app.getSubmitTime());
        data.put("approveTime", app.getApproveTime());
        data.put("approveRemark", app.getApproveRemark());
        data.put("tripInfoList", getTripInfoList(id));
        data.put("categoryDetails", getCategoryDetails(id));
        data.put("receipts", getApplicationReceipts(id));
        data.put("attachments", reimbAttachmentMapper.selectByApplicationId(id));
        return AjaxResult.success(data);
    }

    @PostMapping("/approve")
    @ResponseBody
    public AjaxResult approve(@RequestParam String id, @RequestParam String action,
                              @RequestParam(required = false) String approveRemark,
                              HttpServletRequest request)
    {
        ClientCompanyAccount account = ClientLoginController.currentClientAccount(request);
        ClientCompanyConfig company = ClientLoginController.currentClientCompany(request);
        if (account == null || company == null)
        {
            return AjaxResult.error("请先登录");
        }
        CyReimbApplication app = reimbApplicationService.selectCyReimbApplicationById(id);
        if (app == null || !company.getCompanyId().equals(app.getCompanyId()))
        {
            return AjaxResult.error("报销单不存在");
        }
        if (!"approvedB".equals(app.getStatus()))
        {
            return AjaxResult.error("当前报销单不在企业待审批状态");
        }
        String targetStatus;
        if ("approved".equals(action))
        {
            targetStatus = "approvedC";
        }
        else if ("rejected".equals(action))
        {
            if (StringUtils.isEmpty(approveRemark))
            {
                return AjaxResult.error("退回时必须填写审批意见");
            }
            targetStatus = "rejectedC";
        }
        else
        {
            return AjaxResult.error("审批动作不正确");
        }
        String approver = account.getLoginName();
        return toAjax(reimbApplicationService.approveReimbApplication(id, targetStatus, approveRemark, approver));
    }

    private List<Map<String, Object>> getTripInfoList(String applicationId)
    {
        List<CyReimbTripInfo> trips = reimbTripInfoMapper.selectCyReimbTripInfoByApplicationId(applicationId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (CyReimbTripInfo trip : trips)
        {
            Map<String, Object> item = new HashMap<>();
            item.put("departureCity", trip.getDepartureCity());
            item.put("destinationCity", trip.getDestinationCity());
            item.put("departureTime", trip.getDepartureTime());
            item.put("arrivalTime", trip.getArrivalTime());
            item.put("tripType", trip.getTripType());
            item.put("ticketPrice", trip.getTicketPrice());
            item.put("receiptCount", trip.getReceiptCount());
            result.add(item);
        }
        return result;
    }

    private List<Map<String, Object>> getCategoryDetails(String applicationId)
    {
        List<CyReimbCategoryDetail> details = reimbCategoryDetailMapper.selectCyReimbCategoryDetailByApplicationId(applicationId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (CyReimbCategoryDetail detail : details)
        {
            Map<String, Object> item = new HashMap<>();
            item.put("categoryCode", detail.getCategoryCode());
            item.put("categoryName", detail.getCategoryName());
            item.put("configType", detail.getConfigType());
            item.put("receiptCount", detail.getReceiptCount());
            item.put("receiptTotalAmount", detail.getReceiptTotalAmount());
            item.put("limitPerDay", detail.getLimitPerDay());
            item.put("policyMaxAmount", detail.getPolicyMaxAmount());
            item.put("subsidyPerDay", detail.getSubsidyPerDay());
            item.put("manualSubsidyAmount", detail.getManualSubsidyAmount());
            item.put("actualMaxAmount", detail.getActualMaxAmount());
            result.add(item);
        }
        return result;
    }

    private List<Map<String, Object>> getApplicationReceipts(String applicationId)
    {
        Set<String> receiptIds = new LinkedHashSet<>();
        List<CyReimbCategoryDetail> details = reimbCategoryDetailMapper.selectCyReimbCategoryDetailByApplicationId(applicationId);
        for (CyReimbCategoryDetail detail : details)
        {
            if (StringUtils.isNotEmpty(detail.getReceiptIds()))
            {
                JSONArray ids = JSONArray.parseArray(detail.getReceiptIds());
                for (int i = 0; i < ids.size(); i++)
                {
                    receiptIds.add(ids.getString(i));
                }
            }
        }

        List<Map<String, Object>> receipts = new ArrayList<>();
        for (String receiptId : receiptIds)
        {
            CyReceiptInfo receipt = receiptInfoMapper.selectCyReceiptInfoById(receiptId);
            if (receipt != null)
            {
                Map<String, Object> item = new HashMap<>();
                item.put("id", receipt.getId());
                item.put("invoiceNumber", receipt.getInvoiceNumber());
                item.put("receiptType", receipt.getReceiptType());
                item.put("totalAmount", receipt.getTotalAmount());
                item.put("verifyStatus", receipt.getVerifyStatus());
                item.put("imageUrl", receipt.getImageUrl());
                receipts.add(item);
            }
        }
        return receipts;
    }
}
