package com.ruoyi.web.controller.chengyun;

import java.util.ArrayList;
import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.math.BigDecimal;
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
import com.ruoyi.chengyun.domain.CyReimbTripInfo;
import com.ruoyi.chengyun.domain.CyReimbLodgingInfo;
import com.ruoyi.chengyun.domain.CyEmployeeInfo;
import com.ruoyi.chengyun.domain.CyScanConnection;
import com.ruoyi.chengyun.domain.CyPaperReimbUpload;
import com.ruoyi.chengyun.domain.CyPaperReceiptUpload;
import com.ruoyi.chengyun.domain.CyReimbAttachment;
import com.ruoyi.chengyun.domain.CyCompanyPolicyCityLimit;
import com.ruoyi.chengyun.domain.CyCompanyPolicyCityRel;
import com.ruoyi.chengyun.domain.CyCompanyTravelCategory;
import com.ruoyi.chengyun.service.ICyReimbApplicationService;
import com.ruoyi.chengyun.service.ICyReimbTripInfoService;
import com.ruoyi.chengyun.service.ICyReimbLodgingInfoService;
import com.ruoyi.chengyun.service.ICyEmployeeInfoService;
import com.ruoyi.chengyun.service.ICyReimbProcessLogService;
import com.ruoyi.chengyun.mapper.CyReimbCategoryDetailMapper;
import com.ruoyi.chengyun.mapper.CyReceiptInfoMapper;
import com.ruoyi.chengyun.mapper.CyReimbApplicationMapper;
import com.ruoyi.chengyun.mapper.CyScanConnectionMapper;
import com.ruoyi.chengyun.mapper.CyPaperReimbUploadMapper;
import com.ruoyi.chengyun.mapper.CyPaperReceiptUploadMapper;
import com.ruoyi.chengyun.mapper.CyReimbAttachmentMapper;
import com.ruoyi.chengyun.mapper.CyCompanyPolicyCityLimitMapper;
import com.ruoyi.chengyun.mapper.CyCompanyPolicyCityRelMapper;
import com.ruoyi.chengyun.mapper.CyCompanyTravelCategoryMapper;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 纸质报销单审核Controller
 *
 * @author ruoyi
 */
@Controller
@RequestMapping("/chengyun/paperReimbAudit")
public class PaperReimbAuditController extends BaseController
{
    private static final long PHONE_HEARTBEAT_TIMEOUT = 15000L;

    private String prefix = "chengyun/paperReimbAudit";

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
    private ICyEmployeeInfoService employeeInfoService;

    @Autowired
    private CyReimbApplicationMapper reimbApplicationMapper;

    @Autowired
    private ICyReimbProcessLogService processLogService;

    @Autowired
    private CyScanConnectionMapper scanConnectionMapper;

    @Autowired
    private CyPaperReimbUploadMapper paperReimbUploadMapper;

    @Autowired
    private CyPaperReceiptUploadMapper paperReceiptUploadMapper;

    @Autowired
    private CyReimbAttachmentMapper reimbAttachmentMapper;

    @Autowired
    private CyCompanyTravelCategoryMapper travelCategoryMapper;

    @Autowired
    private CyCompanyPolicyCityLimitMapper cityLimitMapper;

    @Autowired
    private CyCompanyPolicyCityRelMapper cityRelMapper;

    @RequiresPermissions("chengyun:paperReimbAudit:view")
    @GetMapping()
    public String paperReimbAudit()
    {
        return prefix + "/paperReimbAudit";
    }

    /**
     * 查询纸质报销申请列表
     * 只查询数据来源为"线下纸质"的报销单，状态由查询条件控制，默认查询所有状态
     */
    @RequiresPermissions("chengyun:paperReimbAudit:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(CyReimbApplication cyReimbApplication)
    {
        startPage();
        // 只限定数据来源为线下纸质，不强制限定报销单状态
        cyReimbApplication.setDataSource("线下纸质");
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
     * 导出纸质报销申请列表
     */
    @RequiresPermissions("chengyun:paperReimbAudit:export")
    @Log(title = "纸质报销申请", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    @ResponseBody
    public AjaxResult export(CyReimbApplication cyReimbApplication)
    {
        // 导出与列表一致，默认包含线下纸质的所有状态
        cyReimbApplication.setDataSource("线下纸质");
        List<CyReimbApplication> list = cyReimbApplicationService.selectCyReimbApplicationList(cyReimbApplication);
        ExcelUtil<CyReimbApplication> util = new ExcelUtil<CyReimbApplication>(CyReimbApplication.class);
        return util.exportExcel(list, "纸质报销申请数据");
    }

    /**
     * 查看纸质报销申请详情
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
     * 纸质报销单录入后自动进入客户审核通过状态，不再走人工审核
     */
    @RequiresPermissions("chengyun:paperReimbAudit:approve")
    @Log(title = "纸质报销审核", businessType = BusinessType.UPDATE)
    @PostMapping("/approve")
    @ResponseBody
    public AjaxResult approve(String id, String status, String approveRemark, String paperStatusSelections)
    {
        return error("纸质报销单无需审核，录入提交后已自动进入客户审核通过状态");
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

            // 批量更新票据使用状态为"3"（退回）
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
    @RequiresPermissions("chengyun:paperReimbAudit:approve")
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
     * 查看所有纸质报销申请列表
     */
    @RequiresPermissions("chengyun:paperReimbAudit:listAll")
    @PostMapping("/listAll")
    @ResponseBody
    public TableDataInfo listAll(CyReimbApplication cyReimbApplication)
    {
        startPage();
        cyReimbApplication.setDataSource("线下纸质");
        List<CyReimbApplication> list = cyReimbApplicationService.selectCyReimbApplicationList(cyReimbApplication);
        return getDataTable(list);
    }

    @RequiresPermissions("chengyun:paperReimbAudit:add")
    @PostMapping("/searchEmployee")
    @ResponseBody
    public AjaxResult searchEmployee(String employeeName)
    {
        if (StringUtils.isEmpty(employeeName) || employeeName.length() < 2)
        {
            return AjaxResult.success(new ArrayList<>());
        }
        List<CyEmployeeInfo> list = employeeInfoService.searchEmployeeByName(employeeName);
        return AjaxResult.success(list);
    }

    @RequiresPermissions("chengyun:paperReimbAudit:add")
    @PostMapping("/createPaperReimb")
    @ResponseBody
    public AjaxResult createPaperReimb(String employeeId, String employeeName, String companyId, String companyName,
                                        String idCardNo, String destinationCity, String destinationCityCode,
                                        String startDate, String endDate,
                                        String transportAmount, String lodgingAmount, String subsidyAmount,
                                        String connectionCode)
    {
        if (StringUtils.isEmpty(employeeId))
        {
            return error("请选择员工");
        }
        if (StringUtils.isEmpty(destinationCity))
        {
            return error("请输入出差城市");
        }
        if (StringUtils.isEmpty(startDate) || StringUtils.isEmpty(endDate))
        {
            return error("请选择出差时间");
        }

        try
        {
            BigDecimal transportAmt = parseAmount(transportAmount);
            BigDecimal lodgingAmt = parseAmount(lodgingAmount);
            BigDecimal subsidyAmt = parseAmount(subsidyAmount);
            BigDecimal totalAmt = transportAmt.add(lodgingAmt).add(subsidyAmt);

            CyScanConnection connection = null;
            List<CyPaperReimbUpload> paperSlips = new ArrayList<>();
            List<CyPaperReceiptUpload> uploadedReceipts = new ArrayList<>();
            if (StringUtils.isEmpty(connectionCode))
            {
                return error("请先扫码连接手机并上传纸质报销单");
            }

            connection = scanConnectionMapper.selectByConnectionCode(connectionCode);
            if (connection == null || !"1".equals(connection.getStatus()))
            {
                return error("手机尚未连接，请先扫码连接");
            }
            if (!isPhoneConnectionAlive(connection))
            {
                markPhoneDisconnected(connection);
                return error("手机连接已断开，请扫码重连");
            }

            paperSlips = paperReimbUploadMapper.selectPendingByConnectionId(connection.getId());
            if (paperSlips.isEmpty())
            {
                return error("请先上传纸质报销单");
            }
            uploadedReceipts = paperReceiptUploadMapper.selectPendingByConnectionId(connection.getId());

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date start = sdf.parse(startDate);
            Date end = sdf.parse(endDate);
            long diffDays = (end.getTime() - start.getTime()) / (1000 * 60 * 60 * 24) + 1;
            if (diffDays < 1)
            {
                diffDays = 1;
            }

            PaperAmountSummary amountSummary = calculatePaperAmountSummary(companyId, destinationCity,
                    destinationCityCode, start, end, uploadedReceipts);
            transportAmt = amountSummary.transportReceiptAmount;
            lodgingAmt = resolveSubmittedLodgingAmount(lodgingAmt, amountSummary);
            amountSummary.lodgingReimburseAmount = lodgingAmt;
            amountSummary.reimburseAmount = transportAmt.add(lodgingAmt);
            totalAmt = amountSummary.reimburseAmount.add(subsidyAmt);

            String applicationNo = generateApplicationNo();
            String title = employeeName + "差旅报销（" + startDate + "）";

            CyReimbApplication app = new CyReimbApplication();
            app.setId(java.util.UUID.randomUUID().toString().replace("-", ""));
            app.setApplicationNo(applicationNo);
            app.setEmployeeId(employeeId);
            app.setEmployeeName(employeeName);
            app.setCompanyId(companyId);
            app.setCompanyName(companyName);
            app.setTitle(title);
            app.setReimbType("travel");
            app.setDestinationCity(destinationCity);
            app.setStartDate(start);
            app.setEndDate(end);
            app.setDays((int) diffDays);
            app.setReceiptTotalAmount(amountSummary.receiptTotalAmount);
            app.setReimburseAmount(amountSummary.reimburseAmount);
            app.setSubsidyAmount(subsidyAmt);
            app.setTotalAmount(totalAmt);
            app.setValidationStatus("normal");
            app.setHasUnverifiedReceipt(hasUnverifiedReceipt(uploadedReceipts) ? 1 : 0);
            app.setUnverifiedReceiptIds(toJson(unverifiedReceiptIds(uploadedReceipts)));
            app.setDataSource("线下纸质");
            app.setStatus("approvedC");
            Date now = new Date();
            app.setSubmitTime(now);
            app.setApproveTime(now);
            app.setApproverId(getLoginName());
            app.setApproveRemark("线下纸质录入默认客户审核通过");
            app.setCreateBy(getLoginName());

            int result = cyReimbApplicationService.insertCyReimbApplication(app);

            if (result > 0)
            {
                bindUploadedReceiptsToEmployee(uploadedReceipts, employeeId, employeeName, companyId, companyName);
                savePaperCategoryDetails(app.getId(), amountSummary, subsidyAmt, uploadedReceipts);
                paperReimbUploadMapper.bindApplicationByConnectionId(connection.getId(), app.getId());
                paperReceiptUploadMapper.bindApplicationByConnectionId(connection.getId(), app.getId());
                reimbAttachmentMapper.bindConnection(connection.getId(), app.getId(), companyId, employeeId);

                processLogService.recordProcessLog(
                    app.getId(), applicationNo, "approveC", null, "approvedC",
                    getLoginName(), getLoginName(), "customer", "线下纸质报销单录入，默认客户审核通过"
                );
            }

            return toAjax(result);
        }
        catch (Exception e)
        {
            return error("创建纸质报销单失败：" + e.getMessage());
        }
    }

    @RequiresPermissions("chengyun:paperReimbAudit:add")
    @PostMapping("/calculatePaperAmounts")
    @ResponseBody
    public AjaxResult calculatePaperAmounts(String companyId, String destinationCity, String destinationCityCode,
                                            String startDate, String endDate, String connectionCode)
    {
        try
        {
            List<CyPaperReceiptUpload> uploadedReceipts = new ArrayList<>();
            if (StringUtils.isNotEmpty(connectionCode))
            {
                CyScanConnection connection = scanConnectionMapper.selectByConnectionCode(connectionCode);
                if (connection != null)
                {
                    uploadedReceipts = paperReceiptUploadMapper.selectPendingByConnectionId(connection.getId());
                }
            }

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date start = StringUtils.isNotEmpty(startDate) ? sdf.parse(startDate) : null;
            Date end = StringUtils.isNotEmpty(endDate) ? sdf.parse(endDate) : null;
            PaperAmountSummary summary = calculatePaperAmountSummary(companyId, destinationCity,
                    destinationCityCode, start, end, uploadedReceipts);

            AjaxResult result = AjaxResult.success();
            result.put("transportReceiptAmount", summary.transportReceiptAmount);
            result.put("lodgingReceiptAmount", summary.lodgingReceiptAmount);
            result.put("lodgingDailyLimit", summary.lodgingDailyLimit);
            result.put("lodgingLimitAmount", summary.lodgingLimitAmount);
            result.put("lodgingReimburseAmount", summary.lodgingReimburseAmount);
            result.put("receiptTotalAmount", summary.receiptTotalAmount);
            result.put("reimburseAmount", summary.reimburseAmount);
            result.put("travelDays", summary.travelDays);
            return result;
        }
        catch (Exception e)
        {
            return error("calculate paper amount failed: " + e.getMessage());
        }
    }

    private String generateApplicationNo()
    {
        SimpleDateFormat dateFmt = new SimpleDateFormat("yyyyMMdd");
        String dateStr = dateFmt.format(new Date());
        int count = reimbApplicationMapper.countTodayApplications(dateStr);
        String seq = String.format("%08d", count + 1);
        return "CYYWYBXD" + dateStr + seq;
    }

    @RequiresPermissions("chengyun:paperReimbAudit:add")
    @PostMapping("/getActiveScanConnection")
    @ResponseBody
    public AjaxResult getActiveScanConnection()
    {
        CyScanConnection connection = scanConnectionMapper.selectLatestConnectedByUserId(getUserId().toString());
        AjaxResult result = AjaxResult.success();
        if (connection != null && !isPhoneConnectionAlive(connection))
        {
            markPhoneDisconnected(connection);
            connection = null;
        }
        if (connection != null)
        {
            result.put("connected", true);
            result.put("connectionCode", connection.getConnectionCode());
            result.put("managerUserId", connection.getUserId());
            result.put("managerUserName", connection.getUserName());
            List<CyPaperReimbUpload> paperSlips = paperReimbUploadMapper.selectPendingByConnectionId(connection.getId());
            List<CyPaperReceiptUpload> receipts = paperReceiptUploadMapper.selectPendingByConnectionId(connection.getId());
            List<CyReimbAttachment> attachments = reimbAttachmentMapper.selectByConnectionId(connection.getId());
            result.put("paperSlipCount", paperSlips.size());
            result.put("receiptCount", receipts.size());
            result.put("attachmentCount", attachments.size());
            result.put("uploadCount", paperSlips.size() + receipts.size() + attachments.size());
        }
        else
        {
            result.put("connected", false);
        }
        return result;
    }

    @RequiresPermissions("chengyun:paperReimbAudit:add")
    @PostMapping("/generateScanCode")
    @ResponseBody
    public AjaxResult generateScanCode()
    {
        String connectionCode = "SC" + System.currentTimeMillis() + (int)(Math.random() * 9000 + 1000);
        String userId = getUserId().toString();

        CyScanConnection connection = new CyScanConnection();
        connection.setId(java.util.UUID.randomUUID().toString().replace("-", ""));
        connection.setConnectionCode(connectionCode);
        connection.setUserId(userId);
        connection.setUserName(getLoginName());
        connection.setStatus("0");

        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.add(java.util.Calendar.MINUTE, 30);
        connection.setExpireTime(cal.getTime());

        scanConnectionMapper.insert(connection);

        AjaxResult result = AjaxResult.success();
        result.put("connectionCode", connectionCode);
        result.put("connectionId", connection.getId());
        return result;
    }

    @RequiresPermissions("chengyun:paperReimbAudit:add")
    @PostMapping("/checkScanStatus")
    @ResponseBody
    public AjaxResult checkScanStatus(String connectionCode)
    {
        if (StringUtils.isEmpty(connectionCode))
        {
            return error("连接码不能为空");
        }

        CyScanConnection connection = scanConnectionMapper.selectByConnectionCode(connectionCode);
        if (connection == null)
        {
            return error("连接码不存在");
        }

        if ("1".equals(connection.getStatus()) && !isPhoneConnectionAlive(connection))
        {
            markPhoneDisconnected(connection);
        }

        AjaxResult result = AjaxResult.success();
        result.put("status", connection.getStatus());
        if ("1".equals(connection.getStatus()))
        {
            result.put("managerUserId", connection.getUserId());
            result.put("managerUserName", connection.getUserName());

            List<CyPaperReimbUpload> paperSlips = paperReimbUploadMapper.selectPendingByConnectionId(connection.getId());
            List<CyPaperReceiptUpload> receipts = paperReceiptUploadMapper.selectPendingByConnectionId(connection.getId());
            List<CyReimbAttachment> attachments = reimbAttachmentMapper.selectByConnectionId(connection.getId());
            result.put("paperSlipCount", paperSlips.size());
            result.put("receiptCount", receipts.size());
            result.put("attachmentCount", attachments.size());
            result.put("uploadCount", paperSlips.size() + receipts.size() + attachments.size());
        }
        return result;
    }

    @RequiresPermissions("chengyun:paperReimbAudit:add")
    @PostMapping("/getScanUploads")
    @ResponseBody
    public AjaxResult getScanUploads(String connectionCode)
    {
        if (StringUtils.isEmpty(connectionCode))
        {
            return error("连接码不能为空");
        }

        CyScanConnection connection = scanConnectionMapper.selectByConnectionCode(connectionCode);
        if (connection != null && "1".equals(connection.getStatus()) && !isPhoneConnectionAlive(connection))
        {
            markPhoneDisconnected(connection);
        }
        if (connection == null || !"1".equals(connection.getStatus()))
        {
            AjaxResult result = AjaxResult.success();
            result.put("connected", false);
            result.put("status", connection == null ? "" : connection.getStatus());
            return result;
        }

        List<CyPaperReimbUpload> paperSlips = paperReimbUploadMapper.selectPendingByConnectionId(connection.getId());
        List<CyPaperReceiptUpload> receipts = paperReceiptUploadMapper.selectPendingByConnectionId(connection.getId());
        List<CyReimbAttachment> attachments = reimbAttachmentMapper.selectByConnectionId(connection.getId());
        AjaxResult result = AjaxResult.success();
        result.put("connected", true);
        result.put("status", connection.getStatus());
        result.put("paperSlips", paperSlips);
        result.put("receipts", receipts);
        result.put("attachments", attachments);
        result.put("paperSlipCount", paperSlips.size());
        result.put("receiptCount", receipts.size());
        result.put("attachmentCount", attachments.size());
        result.put("uploadCount", paperSlips.size() + receipts.size() + attachments.size());
        return result;
    }

    private boolean isPhoneConnectionAlive(CyScanConnection connection)
    {
        if (connection == null || !"1".equals(connection.getStatus()))
        {
            return false;
        }
        Date lastActiveTime = connection.getUpdateTime() != null ? connection.getUpdateTime() : connection.getCreateTime();
        if (lastActiveTime == null)
        {
            return false;
        }
        return System.currentTimeMillis() - lastActiveTime.getTime() <= PHONE_HEARTBEAT_TIMEOUT;
    }

    private void markPhoneDisconnected(CyScanConnection connection)
    {
        CyScanConnection updateConn = new CyScanConnection();
        updateConn.setId(connection.getId());
        updateConn.setStatus("3");
        scanConnectionMapper.update(updateConn);
        connection.setStatus("3");
        connection.setUpdateTime(new Date());
    }

    private PaperAmountSummary calculatePaperAmountSummary(String companyId, String destinationCity,
                                                           String destinationCityCode, Date start, Date end,
                                                           List<CyPaperReceiptUpload> uploadedReceipts)
    {
        PaperAmountSummary summary = new PaperAmountSummary();
        summary.travelDays = calculateTravelDays(start, end);

        if (uploadedReceipts != null)
        {
            for (CyPaperReceiptUpload upload : uploadedReceipts)
            {
                CyReceiptInfo receipt = upload.getReceiptInfo();
                if (receipt == null)
                {
                    continue;
                }
                BigDecimal amount = getReceiptAmount(receipt);
                if ("3".equals(receipt.getReceiptIndustry()))
                {
                    summary.transportReceiptAmount = summary.transportReceiptAmount.add(amount);
                }
                else if ("1".equals(receipt.getReceiptIndustry()))
                {
                    summary.lodgingReceiptAmount = summary.lodgingReceiptAmount.add(amount);
                }
            }
        }

        summary.lodgingDailyLimit = resolveLodgingDailyLimit(companyId, destinationCityCode, destinationCity);
        summary.lodgingLimitAmount = summary.lodgingDailyLimit.multiply(new BigDecimal(summary.travelDays));
        if (summary.lodgingLimitAmount.compareTo(BigDecimal.ZERO) > 0
                && summary.lodgingReceiptAmount.compareTo(summary.lodgingLimitAmount) > 0)
        {
            summary.lodgingReimburseAmount = summary.lodgingLimitAmount;
        }
        else
        {
            summary.lodgingReimburseAmount = summary.lodgingReceiptAmount;
        }
        summary.receiptTotalAmount = summary.transportReceiptAmount.add(summary.lodgingReceiptAmount);
        summary.reimburseAmount = summary.transportReceiptAmount.add(summary.lodgingReimburseAmount);
        return summary;
    }

    private int calculateTravelDays(Date start, Date end)
    {
        if (start == null || end == null)
        {
            return 1;
        }
        long days = (end.getTime() - start.getTime()) / (1000 * 60 * 60 * 24) + 1;
        return days < 1 ? 1 : (int) days;
    }

    private BigDecimal resolveLodgingDailyLimit(String companyId, String cityCode, String cityName)
    {
        if (StringUtils.isEmpty(companyId))
        {
            return BigDecimal.ZERO;
        }
        CyCompanyTravelCategory category = travelCategoryMapper.selectByCompanyAndCategory(companyId, "accommodation");
        if (category == null)
        {
            category = travelCategoryMapper.selectByCompanyAndCategory(companyId, "lodging");
        }
        if (category == null)
        {
            return BigDecimal.ZERO;
        }
        if ("1".equals(category.getLimitType()))
        {
            return category.getUnifiedLimit() != null ? category.getUnifiedLimit() : BigDecimal.ZERO;
        }
        if ("2".equals(category.getLimitType()))
        {
            return getCityLimit(category.getId(), cityCode, cityName);
        }
        return category.getUnifiedLimit() != null ? category.getUnifiedLimit() : BigDecimal.ZERO;
    }

    private BigDecimal getCityLimit(String categoryId, String cityCode, String cityName)
    {
        if (StringUtils.isEmpty(categoryId))
        {
            return BigDecimal.ZERO;
        }
        List<CyCompanyPolicyCityLimit> cityLimits = cityLimitMapper.selectByCategoryId(categoryId);
        if (cityLimits == null || cityLimits.isEmpty())
        {
            return BigDecimal.ZERO;
        }
        for (CyCompanyPolicyCityLimit limit : cityLimits)
        {
            List<CyCompanyPolicyCityRel> cityRels = cityRelMapper.selectByCityLimitId(limit.getId());
            for (CyCompanyPolicyCityRel rel : cityRels)
            {
                if ((StringUtils.isNotEmpty(cityCode) && cityCode.equalsIgnoreCase(rel.getCityCode()))
                        || (StringUtils.isNotEmpty(cityName) && cityName.equals(rel.getCityName())))
                {
                    return limit.getLimitAmount() != null ? limit.getLimitAmount() : BigDecimal.ZERO;
                }
            }
        }
        CyCompanyPolicyCityLimit firstLimit = cityLimits.get(0);
        return firstLimit.getLimitAmount() != null ? firstLimit.getLimitAmount() : BigDecimal.ZERO;
    }

    private BigDecimal getReceiptAmount(CyReceiptInfo receipt)
    {
        if (receipt == null)
        {
            return BigDecimal.ZERO;
        }
        if (receipt.getTotalAmount() != null)
        {
            return receipt.getTotalAmount();
        }
        return receipt.getAmount() != null ? receipt.getAmount() : BigDecimal.ZERO;
    }

    private BigDecimal resolveSubmittedLodgingAmount(BigDecimal submittedAmount, PaperAmountSummary amountSummary)
    {
        BigDecimal amount = submittedAmount != null ? submittedAmount : BigDecimal.ZERO;
        if (amount.compareTo(BigDecimal.ZERO) < 0)
        {
            amount = BigDecimal.ZERO;
        }
        BigDecimal maxAmount = amountSummary.lodgingReimburseAmount != null
                ? amountSummary.lodgingReimburseAmount : BigDecimal.ZERO;
        if (maxAmount.compareTo(BigDecimal.ZERO) > 0 && amount.compareTo(maxAmount) > 0)
        {
            return maxAmount;
        }
        return amount;
    }

    private BigDecimal parseAmount(String amount)
    {
        if (StringUtils.isEmpty(amount))
        {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(amount);
    }

    private void bindUploadedReceiptsToEmployee(List<CyPaperReceiptUpload> uploadedReceipts, String employeeId,
                                                String employeeName, String companyId, String companyName)
    {
        for (CyPaperReceiptUpload upload : uploadedReceipts)
        {
            CyReceiptInfo receipt = upload.getReceiptInfo();
            if (receipt != null)
            {
                receipt.setEmployeeId(employeeId);
                receipt.setEmployeeName(employeeName);
                receipt.setCompanyId(companyId);
                receipt.setCompanyName(companyName);
                receipt.setUseStatus("1");
                receiptInfoMapper.updateCyReceiptInfo(receipt);
            }
        }
    }

    private void savePaperCategoryDetails(String applicationId, PaperAmountSummary amountSummary,
                                          BigDecimal subsidyAmt, List<CyPaperReceiptUpload> uploadedReceipts)
    {
        List<String> transportIds = new ArrayList<>();
        List<String> lodgingIds = new ArrayList<>();
        List<String> otherIds = new ArrayList<>();

        for (CyPaperReceiptUpload upload : uploadedReceipts)
        {
            CyReceiptInfo receipt = upload.getReceiptInfo();
            if (receipt == null)
            {
                continue;
            }
            if ("3".equals(receipt.getReceiptIndustry()))
            {
                transportIds.add(receipt.getId());
            }
            else if ("1".equals(receipt.getReceiptIndustry()))
            {
                lodgingIds.add(receipt.getId());
            }
            else
            {
                otherIds.add(receipt.getId());
            }
        }

        BigDecimal transportAmt = amountSummary.transportReceiptAmount;
        BigDecimal lodgingAmt = amountSummary.lodgingReimburseAmount;

        if (transportAmt.compareTo(BigDecimal.ZERO) > 0 || !transportIds.isEmpty())
        {
            insertCategoryDetail(applicationId, "transport", "交通费", "2", transportAmt, transportIds);
        }
        if (lodgingAmt.compareTo(BigDecimal.ZERO) > 0 || !lodgingIds.isEmpty())
        {
            insertCategoryDetail(applicationId, "lodging", "住宿费", "2", lodgingAmt, lodgingIds);
        }
        if (subsidyAmt.compareTo(BigDecimal.ZERO) > 0)
        {
            CyReimbCategoryDetail subsidyDetail = new CyReimbCategoryDetail();
            subsidyDetail.setId(java.util.UUID.randomUUID().toString().replace("-", ""));
            subsidyDetail.setApplicationId(applicationId);
            subsidyDetail.setCategoryCode("subsidy");
            subsidyDetail.setCategoryName("差旅费补助");
            subsidyDetail.setConfigType("1");
            subsidyDetail.setManualSubsidyAmount(subsidyAmt);
            categoryDetailMapper.insertCyReimbCategoryDetail(subsidyDetail);
        }
        if (!otherIds.isEmpty())
        {
            insertCategoryDetail(applicationId, "other", "其他费用", "2", BigDecimal.ZERO, otherIds);
        }
    }

    private void insertCategoryDetail(String applicationId, String code, String name, String configType,
                                      BigDecimal amount, List<String> receiptIds)
    {
        CyReimbCategoryDetail detail = new CyReimbCategoryDetail();
        detail.setId(java.util.UUID.randomUUID().toString().replace("-", ""));
        detail.setApplicationId(applicationId);
        detail.setCategoryCode(code);
        detail.setCategoryName(name);
        detail.setConfigType(configType);
        detail.setReceiptIds(toJson(receiptIds));
        detail.setReceiptCount(receiptIds.size());
        detail.setReceiptTotalAmount(amount);
        detail.setActualMaxAmount(amount);
        categoryDetailMapper.insertCyReimbCategoryDetail(detail);
    }

    private boolean hasUnverifiedReceipt(List<CyPaperReceiptUpload> uploadedReceipts)
    {
        return !unverifiedReceiptIds(uploadedReceipts).isEmpty();
    }

    private List<String> unverifiedReceiptIds(List<CyPaperReceiptUpload> uploadedReceipts)
    {
        List<String> ids = new ArrayList<>();
        for (CyPaperReceiptUpload upload : uploadedReceipts)
        {
            CyReceiptInfo receipt = upload.getReceiptInfo();
            if (receipt != null && !"1".equals(receipt.getVerifyStatus()) && !"3".equals(receipt.getVerifyStatus()))
            {
                ids.add(receipt.getId());
            }
        }
        return ids;
    }

    private String toJson(List<String> ids)
    {
        return com.alibaba.fastjson.JSON.toJSONString(ids == null ? new ArrayList<>() : ids);
    }

    private static class PaperAmountSummary
    {
        private BigDecimal transportReceiptAmount = BigDecimal.ZERO;
        private BigDecimal lodgingReceiptAmount = BigDecimal.ZERO;
        private BigDecimal lodgingDailyLimit = BigDecimal.ZERO;
        private BigDecimal lodgingLimitAmount = BigDecimal.ZERO;
        private BigDecimal lodgingReimburseAmount = BigDecimal.ZERO;
        private BigDecimal receiptTotalAmount = BigDecimal.ZERO;
        private BigDecimal reimburseAmount = BigDecimal.ZERO;
        private int travelDays = 1;
    }
}
