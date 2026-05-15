package com.ruoyi.web.controller.chengyun;

import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashSet;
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
import com.ruoyi.chengyun.domain.CyPaperReimbUpload;
import com.ruoyi.chengyun.domain.CyReimbAttachment;
import com.ruoyi.chengyun.domain.CyReceiptInfo;
import com.ruoyi.chengyun.domain.CyReimbApplication;
import com.ruoyi.chengyun.domain.CyReimbCategoryDetail;
import com.ruoyi.chengyun.domain.CyReimbLodgingInfo;
import com.ruoyi.chengyun.domain.CyReimbTripInfo;
import com.ruoyi.chengyun.mapper.CyPaperReimbUploadMapper;
import com.ruoyi.chengyun.mapper.CyReimbAttachmentMapper;
import com.ruoyi.chengyun.mapper.CyReceiptInfoMapper;
import com.ruoyi.chengyun.mapper.CyReimbCategoryDetailMapper;
import com.ruoyi.chengyun.service.ICyReimbApplicationService;
import com.ruoyi.chengyun.service.ICyReimbLodgingInfoService;
import com.ruoyi.chengyun.service.ICyReimbTripInfoService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;

/**
 * 报销单查询Controller
 */
@Controller
@RequestMapping("/chengyun/reimbQuery")
public class ReimbQueryController extends BaseController
{
    private String prefix = "chengyun/reimbQuery";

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

    @RequiresPermissions("chengyun:reimbQuery:view")
    @GetMapping()
    public String reimbQuery()
    {
        return prefix + "/reimbQuery";
    }

    @RequiresPermissions("chengyun:reimbQuery:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(CyReimbApplication cyReimbApplication)
    {
        startPage();
        List<CyReimbApplication> list = cyReimbApplicationService.selectCyReimbApplicationList(cyReimbApplication);
        appendReceiptStats(list);
        return getDataTable(list);
    }

    @RequiresPermissions("chengyun:reimbQuery:detail")
    @GetMapping("/detail/{id}")
    public String detail(@PathVariable("id") String id, ModelMap mmap)
    {
        CyReimbApplication application = cyReimbApplicationService.selectCyReimbApplicationById(id);
        mmap.put("reimbApplication", application);
        mmap.put("queryOnly", true);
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

        List<CyReimbCategoryDetail> categoryDetails = categoryDetailMapper.selectCyReimbCategoryDetailByApplicationId(id);
        mmap.put("categoryDetails", categoryDetails);

        LinkedHashSet<String> allReceiptIds = new LinkedHashSet<>();
        for (CyReimbCategoryDetail detail : categoryDetails)
        {
            appendReceiptIds(allReceiptIds, detail.getReceiptIds());
        }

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

        List<CyReimbLodgingInfo> lodgingInfoList = lodgingInfoService.selectCyReimbLodgingInfoByApplicationId(id);
        mmap.put("lodgingInfoList", lodgingInfoList);
        for (CyReimbLodgingInfo lodging : lodgingInfoList)
        {
            appendReceiptIds(allReceiptIds, lodging.getReceiptIds());
        }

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

        return "chengyun/reimbAudit/detail";
    }

    private void appendReceiptStats(List<CyReimbApplication> list)
    {
        for (CyReimbApplication app : list)
        {
            try
            {
                List<CyReimbCategoryDetail> categoryDetails = categoryDetailMapper.selectCyReimbCategoryDetailByApplicationId(app.getId());
                List<String> allReceiptIds = new ArrayList<>();
                for (CyReimbCategoryDetail detail : categoryDetails)
                {
                    appendReceiptIds(allReceiptIds, detail.getReceiptIds());
                }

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

                app.setRemark(String.format("共%d张，已验证%d张，未验证%d张，失败%d张",
                        totalCount, verifiedCount, unverifiedCount, failedCount));
            }
            catch (Exception e)
            {
                // 列表统计失败不影响主列表展示。
            }
        }
    }

    private void appendReceiptIds(java.util.Collection<String> allReceiptIds, String receiptIdsJson)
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
            // 忽略无效的票据ID JSON。
        }
    }
}
