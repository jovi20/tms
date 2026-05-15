package com.ruoyi.web.controller.client;

import java.util.ArrayList;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import com.ruoyi.chengyun.domain.ClientCompanyAccount;
import com.ruoyi.chengyun.domain.ClientCompanyConfig;
import com.ruoyi.chengyun.domain.CyReceiptInfo;
import com.ruoyi.chengyun.service.ICyReceiptInfoService;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 企业端票据中心Controller
 */
@Anonymous
@Controller
@RequestMapping("/client/receiptCenter")
public class ClientReceiptCenterController extends BaseController
{
    @Autowired
    private ICyReceiptInfoService receiptInfoService;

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
        return "client/receipt-center";
    }

    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(CyReceiptInfo receiptInfo, HttpServletRequest request)
    {
        ClientCompanyConfig company = ClientLoginController.currentClientCompany(request);
        if (company == null)
        {
            return getDataTable(new ArrayList<CyReceiptInfo>());
        }
        startPage();
        receiptInfo.setCompanyId(company.getCompanyId());
        receiptInfo.setStatus("0");
        return getDataTable(receiptInfoService.selectCyReceiptInfoList(receiptInfo));
    }
}
