package com.ruoyi.web.controller.chengyun;

import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import com.ruoyi.chengyun.domain.CyReceiptInfo;
import com.ruoyi.chengyun.service.ICyReceiptInfoService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 票据管理Controller
 */
@Controller
@RequestMapping("/chengyun/receiptManage")
public class ReceiptManageController extends BaseController
{
    private String prefix = "chengyun/receiptManage";

    @Autowired
    private ICyReceiptInfoService receiptInfoService;

    @RequiresPermissions("chengyun:receiptManage:view")
    @GetMapping()
    public String receiptManage()
    {
        return prefix + "/receiptManage";
    }

    @RequiresPermissions("chengyun:receiptManage:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(CyReceiptInfo receiptInfo)
    {
        startPage();
        receiptInfo.setStatus("0");
        return getDataTable(receiptInfoService.selectCyReceiptInfoList(receiptInfo));
    }
}
