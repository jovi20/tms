package com.ruoyi.web.controller.chengyun;

import java.util.ArrayList;
import java.util.List;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.chengyun.domain.CyReimbApplication;
import com.ruoyi.chengyun.domain.CyReimbCategoryDetail;
import com.ruoyi.chengyun.domain.CyReceiptInfo;
import com.ruoyi.chengyun.domain.CyPaperReimbUpload;
import com.ruoyi.chengyun.domain.CyReimbAttachment;
import com.ruoyi.chengyun.domain.CyReimbTripInfo;
import com.ruoyi.chengyun.domain.CyReimbLodgingInfo;
import com.ruoyi.chengyun.service.ICyReimbApplicationService;
import com.ruoyi.chengyun.service.ICyReimbTripInfoService;
import com.ruoyi.chengyun.service.ICyReimbLodgingInfoService;
import com.ruoyi.chengyun.mapper.CyReimbCategoryDetailMapper;
import com.ruoyi.chengyun.mapper.CyReceiptInfoMapper;
import com.ruoyi.chengyun.mapper.CyPaperReimbUploadMapper;
import com.ruoyi.chengyun.mapper.CyReimbAttachmentMapper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 报销审核Controller
 * 
 * @author ruoyi
 */
@Controller
@RequestMapping("/chengyun/reimbAudit")
public class ReimbAuditController extends BaseController
{
    private static final String PAPER_DATA_SOURCE = "线下纸质";

    private String prefix = "chengyun/reimbAudit";

    @Autowired
    private ICyReimbApplicationService cyReimbApplicationService;

    @Autowired
    private CyReimbCategoryDetailMapper categoryDetailMapper;

    @Autowired
    private CyReceiptInfoMapper receiptInfoMapper;
    
    @Autowired
    private ICyReimbTripInfoService tripInfoService;

    @Autowired
    private ICyReimbLodgingInfoService lodgingInfoService;

    @Autowired
    private CyPaperReimbUploadMapper paperReimbUploadMapper;

    @Autowired
    private CyReimbAttachmentMapper reimbAttachmentMapper;

    @RequiresPermissions("chengyun:reimbAudit:view")
    @GetMapping()
    public String reimbAudit()
    {
        return prefix + "/reimbAudit";
    }

    /**
     * 查询报销申请列表（待审核）
     */
    @RequiresPermissions("chengyun:reimbAudit:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(CyReimbApplication cyReimbApplication)
    {
        startPage();
        // 只查询已提交的报销申请
        cyReimbApplication.setStatus("submitted");
        cyReimbApplication.getParams().put("excludeDataSource", PAPER_DATA_SOURCE);
        List<CyReimbApplication> list = cyReimbApplicationService.selectCyReimbApplicationList(cyReimbApplication);
        
        // 为每个报销单添加票据验证统计信息
        for (CyReimbApplication app : list)
        {
            try
            {
                // 查询类目明细
                List<CyReimbCategoryDetail> categoryDetails = categoryDetailMapper.selectCyReimbCategoryDetailByApplicationId(app.getId());
                
                // 收集所有票据ID
                List<String> allReceiptIds = new ArrayList<>();
                for (CyReimbCategoryDetail detail : categoryDetails)
                {
                    if (StringUtils.isNotEmpty(detail.getReceiptIds()))
                    {
                        JSONArray receiptIdsArray = JSONArray.parseArray(detail.getReceiptIds());
                        for (int i = 0; i < receiptIdsArray.size(); i++)
                        {
                            allReceiptIds.add(receiptIdsArray.getString(i));
                        }
                    }
                }
                
                // 统计票据验证状态
                int totalCount = allReceiptIds.size();
                int verifiedCount = 0;
                int unverifiedCount = 0;
                int failedCount = 0;
                
                for (String receiptId : allReceiptIds)
                {
                    CyReceiptInfo receipt = receiptInfoMapper.selectCyReceiptInfoById(receiptId);
                    if (receipt != null)
                    {
                        if ("1".equals(receipt.getVerifyStatus()))
                        {
                            verifiedCount++;
                        }
                        else if ("0".equals(receipt.getVerifyStatus()))
                        {
                            unverifiedCount++;
                        }
                        else if ("2".equals(receipt.getVerifyStatus()))
                        {
                            failedCount++;
                        }
                    }
                }
                
                // 将统计信息设置到remark字段（临时存储）
                String receiptStats = String.format("共%d张|已验证%d张|未验证%d张|失败%d张", 
                    totalCount, verifiedCount, unverifiedCount, failedCount);
                app.setRemark(receiptStats);
            }
            catch (Exception e)
            {
                // 忽略错误，不影响列表显示
            }
        }
        
        return getDataTable(list);
    }

    /**
     * 导出报销申请列表
     */
    @RequiresPermissions("chengyun:reimbAudit:export")
    @Log(title = "报销申请", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(CyReimbApplication cyReimbApplication)
    {
        cyReimbApplication.setStatus("submitted");
        cyReimbApplication.getParams().put("excludeDataSource", PAPER_DATA_SOURCE);
        List<CyReimbApplication> list = cyReimbApplicationService.selectCyReimbApplicationList(cyReimbApplication);
        ExcelUtil<CyReimbApplication> util = new ExcelUtil<CyReimbApplication>(CyReimbApplication.class);
        return util.exportExcel(list, "报销申请数据");
    }

    /**
     * 查看报销申请详情
     */
    @GetMapping("/detail/{id}")
    public String detail(@PathVariable("id") String id, ModelMap mmap)
    {
        CyReimbApplication application = cyReimbApplicationService.selectCyReimbApplicationById(id);
        mmap.put("reimbApplication", application);
        List<CyPaperReimbUpload> paperReimbUploads = paperReimbUploadMapper.selectByReimbApplicationId(id);
        mmap.put("paperReimbUploads", paperReimbUploads);
        List<CyReimbAttachment> attachments = reimbAttachmentMapper.selectByApplicationId(id);
        mmap.put("attachments", attachments);
        if (application != null && StringUtils.isNotEmpty(application.getValidationDetail()))
        {
            try
            {
                JSONObject validationJson = JSONObject.parseObject(application.getValidationDetail());
                mmap.put("receiptAmountMismatch", validationJson.getBooleanValue("receiptAmountMismatch"));
                mmap.put("receiptAmountMismatchMessage", validationJson.getString("receiptAmountMismatchMessage"));
            }
            catch (Exception e)
            {
                mmap.put("receiptAmountMismatch", false);
                mmap.put("receiptAmountMismatchMessage", "");
            }
        }
        
        // 查询类目明细列表
        List<CyReimbCategoryDetail> categoryDetails = categoryDetailMapper.selectCyReimbCategoryDetailByApplicationId(id);
        mmap.put("categoryDetails", categoryDetails);
        
        // 收集所有票据ID
        java.util.LinkedHashSet<String> allReceiptIds = new java.util.LinkedHashSet<>();
        for (CyReimbCategoryDetail detail : categoryDetails)
        {
            if (StringUtils.isNotEmpty(detail.getReceiptIds()))
            {
                try
                {
                    JSONArray receiptIdsArray = JSONArray.parseArray(detail.getReceiptIds());
                    for (int i = 0; i < receiptIdsArray.size(); i++)
                    {
                        allReceiptIds.add(receiptIdsArray.getString(i));
                    }
                }
                catch (Exception e)
                {
                    // 忽略解析错误
                }
            }
        }
        
        // 查询行程信息列表
        List<CyReimbTripInfo> tripInfoList = tripInfoService.selectCyReimbTripInfoByApplicationId(id);
        mmap.put("tripInfoList", tripInfoList);

        for (CyReimbTripInfo trip : tripInfoList)
        {
            appendReceiptIds(allReceiptIds, trip.getReceiptIds());
            if (StringUtils.isNotEmpty(trip.getReceiptId()))
            {
                allReceiptIds.add(trip.getReceiptId());
            }
        }

        // 查询住宿信息列表
        List<CyReimbLodgingInfo> lodgingInfoList = lodgingInfoService.selectCyReimbLodgingInfoByApplicationId(id);
        mmap.put("lodgingInfoList", lodgingInfoList);

        for (CyReimbLodgingInfo lodging : lodgingInfoList)
        {
            appendReceiptIds(allReceiptIds, lodging.getReceiptIds());
        }

        // 查询所有票据信息
        List<CyReceiptInfo> receiptList = new ArrayList<>();
        for (String receiptId : allReceiptIds)
        {
            CyReceiptInfo receipt = receiptInfoMapper.selectCyReceiptInfoById(receiptId);
            if (receipt != null)
            {
                receiptList.add(receipt);
            }
        }
        mmap.put("receiptList", receiptList);

        return prefix + "/detail";
    }

    private void appendReceiptIds(java.util.Set<String> allReceiptIds, String receiptIdsJson)
    {
        if (StringUtils.isEmpty(receiptIdsJson))
        {
            return;
        }

        try
        {
            JSONArray receiptIdsArray = JSONArray.parseArray(receiptIdsJson);
            for (int i = 0; i < receiptIdsArray.size(); i++)
            {
                allReceiptIds.add(receiptIdsArray.getString(i));
            }
        }
        catch (Exception e)
        {
            // 忽略解析错误
        }
    }

    /**
     * 审核报销申请
     */
    @RequiresPermissions("chengyun:reimbAudit:approve")
    @Log(title = "报销审核", businessType = BusinessType.UPDATE)
    @PostMapping("/approve")
    @ResponseBody
    public AjaxResult approve(String id, String status, String approveRemark, String paperStatusSelections)
    {
        CyReimbApplication application = cyReimbApplicationService.selectCyReimbApplicationById(id);
        if (application == null)
        {
            return error("报销单不存在");
        }
        if (PAPER_DATA_SOURCE.equals(application.getDataSource()))
        {
            return error("纸质报销单请在纸质报销单菜单处理");
        }

        // 转换状态值：前端传approved/rejected，后端存储为approvedB/rejectedB
        if ("approved".equals(status))
        {
            status = "approvedB";
        }
        else if ("rejected".equals(status))
        {
            status = "rejectedB";
        }
        
        // 拒绝时必须填写审批意见
        if ("rejectedB".equals(status) && StringUtils.isEmpty(approveRemark))
        {
            return error("拒绝时必须填写审批意见");
        }
        
        // 如果是通过，需要校验票据状态
        if ("approvedB".equals(status))
        {
            // 查询所有票据
            List<CyReimbCategoryDetail> categoryDetails = categoryDetailMapper.selectCyReimbCategoryDetailByApplicationId(id);
            List<String> allReceiptIds = new ArrayList<>();
            for (CyReimbCategoryDetail detail : categoryDetails)
            {
                if (StringUtils.isNotEmpty(detail.getReceiptIds()))
                {
                    try
                    {
                        JSONArray receiptIdsArray = JSONArray.parseArray(detail.getReceiptIds());
                        for (int i = 0; i < receiptIdsArray.size(); i++)
                        {
                            allReceiptIds.add(receiptIdsArray.getString(i));
                        }
                    }
                    catch (Exception e)
                    {
                        // 忽略解析错误
                    }
                }
            }
            
            // 检查是否有未验证且未勾选状态的票据
            List<String> unhandledReceiptIds = new ArrayList<>();
            for (String receiptId : allReceiptIds)
            {
                CyReceiptInfo receipt = receiptInfoMapper.selectCyReceiptInfoById(receiptId);
                if (receipt != null && "0".equals(receipt.getVerifyStatus()))
                {
                    // 未验证的票据，检查是否在处理列表中
                    boolean handled = false;
                    if (StringUtils.isNotEmpty(paperStatusSelections))
                    {
                        try
                        {
                            JSONArray selections = JSONArray.parseArray(paperStatusSelections);
                            for (int i = 0; i < selections.size(); i++)
                            {
                                JSONObject selection = selections.getJSONObject(i);
                                if (receiptId.equals(selection.getString("receiptId")))
                                {
                                    handled = true;
                                    break;
                                }
                            }
                        }
                        catch (Exception e)
                        {
                            // 忽略解析错误
                        }
                    }
                    
                    if (!handled)
                    {
                        unhandledReceiptIds.add(receiptId);
                    }
                }
            }
            
            // 如果存在未处理的票据，返回特殊码提示前端
            if (!unhandledReceiptIds.isEmpty())
            {
                AjaxResult result = AjaxResult.warn("存在未验证的票据，请选择处理方式");
                result.put("code", 601); // 特殊状态码
                result.put("unhandledReceiptIds", unhandledReceiptIds);
                return result;
            }
            
            // 处理票据状态更新
            if (StringUtils.isNotEmpty(paperStatusSelections))
            {
                try
                {
                    JSONArray selections = JSONArray.parseArray(paperStatusSelections);
                    for (int i = 0; i < selections.size(); i++)
                    {
                        JSONObject selection = selections.getJSONObject(i);
                        String receiptId = selection.getString("receiptId");
                        String paperStatus = selection.getString("paperStatus");
                        
                        CyReceiptInfo receipt = receiptInfoMapper.selectCyReceiptInfoById(receiptId);
                        if (receipt != null && "0".equals(receipt.getVerifyStatus()))
                        {
                            // 标记为纸质状态（3-已收到纸质票，4-无需纸质票）
                            // 审批通过后，这些状态会变为"1"（已验真）
                            receipt.setVerifyStatus(paperStatus);
                            receiptInfoMapper.updateCyReceiptInfo(receipt);
                        }
                    }
                }
                catch (Exception e)
                {
                    return error("处理票据状态失败：" + e.getMessage());
                }
            }
        }
        
        // 如果是通过，需要将标记为纸质状态的票据改为“已验真”
//        if ("approvedB".equals(status))
//        {
//            updatePaperVerifiedReceiptsToVerified(id);
//        }
        
        // 如果是拒绝，需要将票据使用状态更新为“3”（退回）
        if ("rejectedB".equals(status))
        {
            updateReceiptUseStatusToReturned(id);
        }
        
        // 获取当前登录用户ID
        String approverId = getLoginName();
        return toAjax(cyReimbApplicationService.approveReimbApplication(id, status, approveRemark, approverId));
    }
    
    /**
     * 将纸质标记的票据更新为已验真
     */
    private void updatePaperVerifiedReceiptsToVerified(String applicationId)
    {
        try
        {
            // 查询所有关联的票据
            List<CyReimbCategoryDetail> categoryDetails = categoryDetailMapper.selectCyReimbCategoryDetailByApplicationId(applicationId);
            List<String> allReceiptIds = new ArrayList<>();
            for (CyReimbCategoryDetail detail : categoryDetails)
            {
                if (StringUtils.isNotEmpty(detail.getReceiptIds()))
                {
                    try
                    {
                        JSONArray receiptIdsArray = JSONArray.parseArray(detail.getReceiptIds());
                        for (int i = 0; i < receiptIdsArray.size(); i++)
                        {
                            allReceiptIds.add(receiptIdsArray.getString(i));
                        }
                    }
                    catch (Exception e)
                    {
                        // 忽略解析错误
                    }
                }
            }
            
            // 批量更新：将verifyStatus为3或4的票据改为1（已验真）
            int count = 0;
            for (String receiptId : allReceiptIds)
            {
                CyReceiptInfo receipt = receiptInfoMapper.selectCyReceiptInfoById(receiptId);
                if (receipt != null && ("3".equals(receipt.getVerifyStatus()) || "4".equals(receipt.getVerifyStatus())))
                {
                    receipt.setVerifyStatus("1");
                    receiptInfoMapper.updateCyReceiptInfo(receipt);
                    count++;
                }
            }
            
            logger.info("审批通过，已将{}张纸质标记的票据更新为已验真", count);
        }
        catch (Exception e)
        {
            logger.error("更新票据验真状态失败", e);
        }
    }

    /**
     * 将票据使用状态更新为退回
     */
    private void updateReceiptUseStatusToReturned(String applicationId)
    {
        try
        {
            // 查询所有关联的票据
            List<CyReimbCategoryDetail> categoryDetails = categoryDetailMapper.selectCyReimbCategoryDetailByApplicationId(applicationId);
            List<String> allReceiptIds = new ArrayList<>();
            for (CyReimbCategoryDetail detail : categoryDetails)
            {
                if (StringUtils.isNotEmpty(detail.getReceiptIds()))
                {
                    try
                    {
                        JSONArray receiptIdsArray = JSONArray.parseArray(detail.getReceiptIds());
                        for (int i = 0; i < receiptIdsArray.size(); i++)
                        {
                            allReceiptIds.add(receiptIdsArray.getString(i));
                        }
                    }
                    catch (Exception e)
                    {
                        // 忽略解析错误
                    }
                }
            }
            
            // 批量更新票据使用状态为“3”（退回）
            for (String receiptId : allReceiptIds)
            {
                CyReceiptInfo receipt = receiptInfoMapper.selectCyReceiptInfoById(receiptId);
                if (receipt != null)
                {
                    receipt.setUseStatus("3");
                    receiptInfoMapper.updateCyReceiptInfo(receipt);
                }
            }
            
            logger.info("审批拒绝，已将{}张票据的使用状态更新为退回", allReceiptIds.size());
        }
        catch (Exception e)
        {
            logger.error("更新票据使用状态失败", e);
        }
    }

    /**
     * 更新票据纸质状态
     */
    @RequiresPermissions("chengyun:reimbAudit:approve")
    @Log(title = "更新票据纸质状态", businessType = BusinessType.UPDATE)
    @PostMapping("/updateReceiptPaperStatus")
    @ResponseBody
    public AjaxResult updateReceiptPaperStatus(String receiptId, String paperStatus)
    {
        if (StringUtils.isEmpty(receiptId))
        {
            return error("票据ID不能为空");
        }
        
        if (StringUtils.isEmpty(paperStatus) || (!"3".equals(paperStatus) && !"4".equals(paperStatus)))
        {
            return error("无效的纸质状态");
        }
        
        CyReceiptInfo receipt = receiptInfoMapper.selectCyReceiptInfoById(receiptId);
        if (receipt == null)
        {
            return error("票据不存在");
        }
        
        // 只有未验证的票据才能标记纸质状态
        if (!"0".equals(receipt.getVerifyStatus()))
        {
            return error("只能对未验证的票据进行纸质状态标记");
        }
        
        // 更新verifyStatus为纸质状态（3-已收到纸质票，4-无需纸质票）
        receipt.setVerifyStatus(paperStatus);
        int result = receiptInfoMapper.updateCyReceiptInfo(receipt);
        
        return toAjax(result);
    }

    /**
     * 查看所有报销申请列表
     */
    @RequiresPermissions("chengyun:reimbAudit:listAll")
    @PostMapping("/listAll")
    @ResponseBody
    public TableDataInfo listAll(CyReimbApplication cyReimbApplication)
    {
        startPage();
        List<CyReimbApplication> list = cyReimbApplicationService.selectCyReimbApplicationList(cyReimbApplication);
        return getDataTable(list);
    }
}
