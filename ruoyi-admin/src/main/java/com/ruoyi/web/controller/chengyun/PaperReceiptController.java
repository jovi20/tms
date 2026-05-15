package com.ruoyi.web.controller.chengyun;

import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import com.ruoyi.chengyun.domain.CyReceiptInfo;
import com.ruoyi.chengyun.mapper.CyReceiptInfoMapper;
import com.ruoyi.chengyun.service.ICyReceiptInfoService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;

/**
 * 纸质票管理Controller
 */
@Controller
@RequestMapping("/chengyun/paperReceipt")
public class PaperReceiptController extends BaseController
{
    private String prefix = "chengyun/paperReceipt";

    @Autowired
    private ICyReceiptInfoService receiptInfoService;

    @Autowired
    private CyReceiptInfoMapper receiptInfoMapper;

    @RequiresPermissions("chengyun:paperReceipt:view")
    @GetMapping()
    public String paperReceipt()
    {
        return prefix + "/paperReceipt";
    }

    /**
     * 查询纸质票列表：未验真票据或已收到纸质票票据
     */
    @RequiresPermissions("chengyun:paperReceipt:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(CyReceiptInfo receiptInfo)
    {
        startPage();
        return getDataTable(receiptInfoMapper.selectPaperReceiptList(receiptInfo));
    }

    /**
     * 标记已收到纸质票
     */
    @RequiresPermissions("chengyun:paperReceipt:markReceived")
    @Log(title = "纸质票管理", businessType = BusinessType.UPDATE)
    @PostMapping("/markReceived")
    @ResponseBody
    public AjaxResult markReceived(@RequestParam("id") String id)
    {
        if (StringUtils.isEmpty(id))
        {
            return AjaxResult.error("票据ID不能为空");
        }
        CyReceiptInfo receiptInfo = receiptInfoService.selectCyReceiptInfoById(id);
        if (receiptInfo == null || "1".equals(receiptInfo.getStatus()))
        {
            return AjaxResult.error("票据不存在");
        }
        receiptInfo.setMailStatus("1");
        receiptInfo.setVerifyStatus("3");
        return toAjax(receiptInfoService.updateCyReceiptInfo(receiptInfo));
    }

}
