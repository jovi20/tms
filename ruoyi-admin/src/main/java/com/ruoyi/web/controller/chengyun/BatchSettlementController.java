package com.ruoyi.web.controller.chengyun;

import java.util.List;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import com.ruoyi.chengyun.domain.BatchSettlement;
import com.ruoyi.chengyun.domain.BatchSettlementDetail;
import com.ruoyi.chengyun.domain.BatchSettlementSummary;
import com.ruoyi.chengyun.service.IBatchSettlementService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;

/**
 * 批次结算中心Controller
 */
@Controller
@RequestMapping("/chengyun/batchSettlement")
public class BatchSettlementController extends BaseController
{
    private String prefix = "chengyun/batchSettlement";

    @Autowired
    private IBatchSettlementService batchSettlementService;

    @RequiresPermissions("chengyun:batchSettlement:create:view")
    @GetMapping("/create")
    public String create()
    {
        return prefix + "/create";
    }

    @RequiresPermissions("chengyun:batchSettlement:create:list")
    @PostMapping("/create/list")
    @ResponseBody
    public TableDataInfo createList(BatchSettlementSummary summary)
    {
        startPage();
        List<BatchSettlementSummary> list = batchSettlementService.selectCreateBatchSummaryList(summary);
        return getDataTable(list);
    }

    @RequiresPermissions("chengyun:batchSettlement:create:list")
    @PostMapping("/create/detailList")
    @ResponseBody
    public TableDataInfo createDetailList(BatchSettlementSummary summary)
    {
        startPage();
        List<BatchSettlementDetail> list = batchSettlementService.selectCreateBatchDetailList(summary);
        return getDataTable(list);
    }

    @Log(title = "批次结算单", businessType = BusinessType.INSERT)
    @RequiresPermissions("chengyun:batchSettlement:create:launch")
    @PostMapping("/create/launch")
    @ResponseBody
    public AjaxResult launch(BatchSettlementSummary params)
    {
        return batchSettlementService.launch(params, getLoginName(), getSysUser().getUserName());
    }

    @RequiresPermissions("chengyun:batchSettlement:query:view")
    @GetMapping("/query")
    public String query()
    {
        return prefix + "/query";
    }

    @RequiresPermissions("chengyun:batchSettlement:query:list")
    @PostMapping("/query/list")
    @ResponseBody
    public TableDataInfo queryList(BatchSettlement settlement)
    {
        startPage();
        return getDataTable(batchSettlementService.selectBatchSettlementList(settlement));
    }

    @RequiresPermissions("chengyun:batchSettlement:query:list")
    @PostMapping("/query/detailList")
    @ResponseBody
    public TableDataInfo queryDetailList(BatchSettlementDetail detail)
    {
        startPage();
        return getDataTable(batchSettlementService.selectBatchSettlementDetailList(detail));
    }

    @RequiresPermissions("chengyun:batchSettlement:failed:view")
    @GetMapping("/failed")
    public String failed()
    {
        return prefix + "/failed";
    }

    @RequiresPermissions("chengyun:batchSettlement:failed:list")
    @PostMapping("/failed/list")
    @ResponseBody
    public TableDataInfo failedList(BatchSettlement settlement)
    {
        startPage();
        settlement.setStatus("rejected");
        return getDataTable(batchSettlementService.selectBatchSettlementList(settlement));
    }

    @RequiresPermissions("chengyun:batchSettlement:failed:list")
    @PostMapping("/failed/detailList")
    @ResponseBody
    public TableDataInfo failedDetailList(BatchSettlementDetail detail)
    {
        startPage();
        return getDataTable(batchSettlementService.selectBatchSettlementDetailList(detail));
    }

    @Log(title = "失败批次退回员工", businessType = BusinessType.UPDATE)
    @RequiresPermissions("chengyun:batchSettlement:failed:return")
    @PostMapping("/failed/return")
    @ResponseBody
    public AjaxResult failedReturn(@RequestParam String settlementId, @RequestParam String detailIds,
                                   @RequestParam String returnRemark)
    {
        return batchSettlementService.returnDetailsToEmployee(settlementId, detailIds, returnRemark, getLoginName(), getSysUser().getUserName());
    }

    @RequiresPermissions("chengyun:batchSettlement:paymentApply:view")
    @GetMapping("/paymentApply")
    public String paymentApply()
    {
        return prefix + "/payment-apply";
    }

    @RequiresPermissions("chengyun:batchSettlement:paymentApply:list")
    @PostMapping("/paymentApply/list")
    @ResponseBody
    public TableDataInfo paymentApplyList(BatchSettlement settlement)
    {
        startPage();
        settlement.getParams().put("paymentScope", "1");
        return getDataTable(batchSettlementService.selectBatchSettlementList(settlement));
    }

    @RequiresPermissions("chengyun:batchSettlement:paymentApply:list")
    @PostMapping("/paymentApply/detailList")
    @ResponseBody
    public TableDataInfo paymentApplyDetailList(BatchSettlementDetail detail)
    {
        startPage();
        return getDataTable(batchSettlementService.selectBatchSettlementDetailList(detail));
    }

    @Log(title = "批次发起付款", businessType = BusinessType.UPDATE)
    @RequiresPermissions("chengyun:batchSettlement:paymentApply:start")
    @PostMapping("/paymentApply/start")
    @ResponseBody
    public AjaxResult startPayment(@RequestParam String settlementId,
                                   @RequestParam(required = false) String paymentRemark)
    {
        return batchSettlementService.startPayment(settlementId, paymentRemark, getLoginName(), getSysUser().getUserName());
    }

    @Log(title = "批次付款完成", businessType = BusinessType.UPDATE)
    @RequiresPermissions("chengyun:batchSettlement:paymentApply:finish")
    @PostMapping("/paymentApply/finish")
    @ResponseBody
    public AjaxResult finishPayment(@RequestParam String settlementId,
                                    @RequestParam(required = false) String paymentRemark)
    {
        return batchSettlementService.finishPayment(settlementId, paymentRemark, getLoginName(), getSysUser().getUserName());
    }

    @Log(title = "批次付款退回", businessType = BusinessType.UPDATE)
    @RequiresPermissions("chengyun:batchSettlement:paymentApply:return")
    @PostMapping("/paymentApply/return")
    @ResponseBody
    public AjaxResult returnPayment(@RequestParam String settlementId,
                                    @RequestParam(required = false) String detailIds,
                                    @RequestParam String returnReason)
    {
        return batchSettlementService.returnPayment(settlementId, detailIds, returnReason, getLoginName(), getSysUser().getUserName());
    }

    @Log(title = "付款退回员工", businessType = BusinessType.UPDATE)
    @RequiresPermissions("chengyun:batchSettlement:paymentApply:returnEmployee")
    @PostMapping("/paymentApply/returnEmployee")
    @ResponseBody
    public AjaxResult paymentReturnEmployee(@RequestParam String settlementId, @RequestParam String detailIds,
                                            @RequestParam String returnRemark)
    {
        return batchSettlementService.returnDetailsToEmployee(settlementId, detailIds, returnRemark, getLoginName(), getSysUser().getUserName());
    }

    @Log(title = "导出付款明细", businessType = BusinessType.EXPORT)
    @RequiresPermissions("chengyun:batchSettlement:paymentApply:export")
    @PostMapping("/paymentApply/export")
    @ResponseBody
    public AjaxResult exportPaymentDetails(BatchSettlementDetail detail)
    {
        List<BatchSettlementDetail> list = batchSettlementService.selectBatchSettlementDetailList(detail);
        ExcelUtil<BatchSettlementDetail> util = new ExcelUtil<BatchSettlementDetail>(BatchSettlementDetail.class);
        return util.exportExcel(list, "批次付款明细");
    }
}
