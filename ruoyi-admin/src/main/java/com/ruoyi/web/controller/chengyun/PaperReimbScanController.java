package com.ruoyi.web.controller.chengyun;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import com.alibaba.fastjson.JSONObject;
import com.ruoyi.chengyun.domain.CyPaperReceiptUpload;
import com.ruoyi.chengyun.domain.CyPaperReimbUpload;
import com.ruoyi.chengyun.domain.CyReceiptInfo;
import com.ruoyi.chengyun.domain.CyReimbAttachment;
import com.ruoyi.chengyun.domain.CyScanConnection;
import com.ruoyi.chengyun.mapper.CyPaperReceiptUploadMapper;
import com.ruoyi.chengyun.mapper.CyPaperReimbUploadMapper;
import com.ruoyi.chengyun.mapper.CyReceiptInfoMapper;
import com.ruoyi.chengyun.mapper.CyReimbAttachmentMapper;
import com.ruoyi.chengyun.mapper.CyScanConnectionMapper;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.BaiwangService;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.AliOssService;
import com.ruoyi.common.utils.uuid.IdUtils;

/**
 * 管理端纸质报销单扫码上传插件页.
 */
@Controller
@RequestMapping("/chengyun/paperReimbAudit/scan")
public class PaperReimbScanController extends BaseController
{
    private static final String TEMPLATE_PREFIX = "chengyun/paperReimbAudit";
    private static final String PAPER_COMPANY_ID = "paper-reimb";
    private static final String PAPER_COMPANY_NAME = "纸质报销扫码";

    @Autowired
    private CyScanConnectionMapper scanConnectionMapper;

    @Autowired
    private CyPaperReimbUploadMapper paperReimbUploadMapper;

    @Autowired
    private CyPaperReceiptUploadMapper paperReceiptUploadMapper;

    @Autowired
    private CyReceiptInfoMapper receiptInfoMapper;

    @Autowired
    private CyReimbAttachmentMapper reimbAttachmentMapper;

    @Autowired
    private AliOssService aliOssService;

    @Autowired
    private BaiwangService baiwangService;

    private static final int MAX_ATTACHMENT_COUNT = 9;

    @Anonymous
    @GetMapping("/connect")
    public String connectPage(@RequestParam("code") String code, ModelMap mmap)
    {
        mmap.put("connectionCode", code);
        return TEMPLATE_PREFIX + "/scan-connect";
    }

    @Anonymous
    @GetMapping("/upload")
    public String uploadPage(@RequestParam("code") String code, ModelMap mmap)
    {
        CyScanConnection connection = scanConnectionMapper.selectByConnectionCode(code);
        if (connection == null || !"1".equals(connection.getStatus()))
        {
            return "redirect:/chengyun/paperReimbAudit/scan/connect?code=" + code;
        }

        List<CyPaperReimbUpload> paperSlips = paperReimbUploadMapper.selectPendingByConnectionId(connection.getId());
        List<CyPaperReceiptUpload> receipts = paperReceiptUploadMapper.selectPendingByConnectionId(connection.getId());
        mmap.put("connectionCode", code);
        mmap.put("managerUserId", connection.getUserId());
        mmap.put("managerUserName", connection.getUserName());
        mmap.put("paperSlipCount", paperSlips.size());
        mmap.put("receiptCount", receipts.size());
        return TEMPLATE_PREFIX + "/scan-upload";
    }

    @Anonymous
    @PostMapping("/confirmConnect")
    @ResponseBody
    public AjaxResult confirmConnect(String connectionCode)
    {
        CyScanConnection connection = validateConnectionCode(connectionCode, false);
        if (connection == null)
        {
            return error("连接码不存在");
        }

        if ("2".equals(connection.getStatus()))
        {
            return error("连接码已过期，请在管理端重新生成二维码");
        }

        if (connection.getExpireTime() != null && connection.getExpireTime().before(new Date()) && !"1".equals(connection.getStatus()))
        {
            CyScanConnection updateConn = new CyScanConnection();
            updateConn.setId(connection.getId());
            updateConn.setStatus("2");
            scanConnectionMapper.update(updateConn);
            return error("连接码已过期，请在管理端重新生成二维码");
        }

        if ("0".equals(connection.getStatus()) || "1".equals(connection.getStatus()) || "3".equals(connection.getStatus()))
        {
            touchConnection(connection);
            connection.setStatus("1");
        }

        AjaxResult result = AjaxResult.success("连接成功");
        result.put("managerUserId", connection.getUserId());
        result.put("managerUserName", connection.getUserName());
        return result;
    }

    @Anonymous
    @PostMapping("/heartbeat")
    @ResponseBody
    public AjaxResult heartbeat(String connectionCode)
    {
        CyScanConnection connection = validateConnectionCode(connectionCode, false);
        if (connection == null)
        {
            return error("连接码不存在");
        }
        if ("2".equals(connection.getStatus()))
        {
            return error("连接码已过期");
        }
        if (!"1".equals(connection.getStatus()))
        {
            return error("连接已断开，请重新扫码");
        }
        if (connection.getExpireTime() != null && connection.getExpireTime().before(new Date()))
        {
            CyScanConnection updateConn = new CyScanConnection();
            updateConn.setId(connection.getId());
            updateConn.setStatus("2");
            scanConnectionMapper.update(updateConn);
            return error("连接码已过期");
        }

        touchConnection(connection);
        return AjaxResult.success("在线");
    }

    @Anonymous
    @PostMapping("/disconnect")
    @ResponseBody
    public AjaxResult disconnect(String connectionCode)
    {
        CyScanConnection connection = validateConnectionCode(connectionCode, false);
        if (connection != null && "1".equals(connection.getStatus()))
        {
            CyScanConnection updateConn = new CyScanConnection();
            updateConn.setId(connection.getId());
            updateConn.setStatus("3");
            scanConnectionMapper.update(updateConn);
        }
        return AjaxResult.success("连接已断开");
    }

    @Anonymous
    @PostMapping("/getConnectionStatus")
    @ResponseBody
    public AjaxResult getConnectionStatus(String connectionCode)
    {
        CyScanConnection connection = validateConnectionCode(connectionCode, false);
        if (connection == null)
        {
            return error("连接码不存在");
        }

        AjaxResult result = AjaxResult.success();
        result.put("status", connection.getStatus());
        if ("1".equals(connection.getStatus()))
        {
            result.put("managerUserId", connection.getUserId());
            result.put("managerUserName", connection.getUserName());
            putUploadCounts(result, connection);
        }
        return result;
    }

    @Anonymous
    @PostMapping("/uploadPaperSlip")
    @ResponseBody
    public AjaxResult uploadPaperSlip(String connectionCode, @RequestParam("file") MultipartFile file)
    {
        CyScanConnection connection = validateUpload(connectionCode, file);
        if (connection == null)
        {
            return error("连接无效，请重新扫码连接");
        }

        try
        {
            touchConnection(connection);
            String imageUrl = aliOssService.uploadFile(file, PAPER_COMPANY_ID, connection.getUserId());

            CyPaperReimbUpload upload = new CyPaperReimbUpload();
            upload.setId(UUID.randomUUID().toString().replace("-", ""));
            upload.setConnectionId(connection.getId());
            upload.setManagerUserId(connection.getUserId());
            upload.setManagerUserName(connection.getUserName());
            upload.setImageUrl(imageUrl);
            upload.setStatus("0");
            paperReimbUploadMapper.insert(upload);

            AjaxResult result = AjaxResult.success("纸质报销单上传成功");
            result.put("imageUrl", imageUrl);
            putUploadCounts(result, connection);
            return result;
        }
        catch (Exception e)
        {
            return error("上传失败：" + e.getMessage());
        }
    }

    @Anonymous
    @PostMapping("/uploadReceipt")
    @ResponseBody
    public AjaxResult uploadReceipt(String connectionCode, @RequestParam("file") MultipartFile file)
    {
        CyScanConnection connection = validateUpload(connectionCode, file);
        if (connection == null)
        {
            return error("连接无效，请重新扫码连接");
        }

        try
        {
            touchConnection(connection);
            String imageUrl = aliOssService.uploadFile(file, PAPER_COMPANY_ID, connection.getUserId());
            Map<String, Object> ocrResult = recognizeReceipt(imageUrl);

            String receiptType = defaultString(ocrResult.get("receiptType"), "999");
            String invoiceNumber = defaultString(ocrResult.get("invoiceNumber"), generateNonInvoiceNumber());
            boolean needVerify = needVerify(receiptType);

            if (needVerify && StringUtils.isNotEmpty(invoiceNumber))
            {
                CyReceiptInfo existing = receiptInfoMapper.selectByInvoiceNumber(invoiceNumber);
                if (existing != null)
                {
                    return error("该票据已存在，请勿重复上传");
                }
            }

            CyReceiptInfo receipt = buildReceipt(connection, imageUrl, ocrResult, receiptType, invoiceNumber, needVerify);
            receiptInfoMapper.insertCyReceiptInfo(receipt);

            Map<String, Object> validateResult = null;
            if (needVerify)
            {
                validateResult = verifyReceipt(receipt, ocrResult);
                receiptInfoMapper.updateCyReceiptInfo(receipt);
            }

            CyPaperReceiptUpload upload = new CyPaperReceiptUpload();
            upload.setId(UUID.randomUUID().toString().replace("-", ""));
            upload.setConnectionId(connection.getId());
            upload.setManagerUserId(connection.getUserId());
            upload.setManagerUserName(connection.getUserName());
            upload.setReceiptId(receipt.getId());
            upload.setStatus("0");
            paperReceiptUploadMapper.insert(upload);

            AjaxResult result = AjaxResult.success("单据上传成功");
            result.put("receiptId", receipt.getId());
            result.put("receiptType", receipt.getReceiptType());
            result.put("verifyStatus", receipt.getVerifyStatus());
            result.put("imageUrl", imageUrl);
            if (validateResult != null)
            {
                result.put("validateResult", validateResult);
            }
            putUploadCounts(result, connection);
            return result;
        }
        catch (Exception e)
        {
            logger.error("纸质报销扫码单据上传失败", e);
            return error("上传失败：" + e.getMessage());
        }
    }

    @Anonymous
    @PostMapping("/uploadAttachment")
    @ResponseBody
    public AjaxResult uploadAttachment(String connectionCode, @RequestParam("file") MultipartFile file)
    {
        return uploadScannedAttachment(connectionCode, file);
    }

    @Anonymous
    @GetMapping("/getUploadedList")
    @ResponseBody
    public AjaxResult getUploadedList(String connectionCode)
    {
        CyScanConnection connection = validateConnectionCode(connectionCode, false);
        if (connection == null)
        {
            return error("连接码不存在");
        }

        AjaxResult result = AjaxResult.success();
        result.put("paperSlips", paperReimbUploadMapper.selectPendingByConnectionId(connection.getId()));
        result.put("receipts", paperReceiptUploadMapper.selectPendingByConnectionId(connection.getId()));
        result.put("attachments", reimbAttachmentMapper.selectByConnectionId(connection.getId()));
        putUploadCounts(result, connection);
        return result;
    }

    private CyScanConnection validateUpload(String connectionCode, MultipartFile file)
    {
        if (StringUtils.isEmpty(connectionCode) || file == null || file.isEmpty())
        {
            return null;
        }
        CyScanConnection connection = scanConnectionMapper.selectByConnectionCode(connectionCode);
        if (connection == null || !"1".equals(connection.getStatus()) || StringUtils.isEmpty(connection.getUserId()))
        {
            return null;
        }
        return connection;
    }

    private CyScanConnection validateConnectionCode(String connectionCode, boolean requireConnected)
    {
        if (StringUtils.isEmpty(connectionCode))
        {
            return null;
        }
        CyScanConnection connection = scanConnectionMapper.selectByConnectionCode(connectionCode);
        if (requireConnected && (connection == null || !"1".equals(connection.getStatus())))
        {
            return null;
        }
        return connection;
    }

    private void touchConnection(CyScanConnection connection)
    {
        CyScanConnection updateConn = new CyScanConnection();
        updateConn.setId(connection.getId());
        updateConn.setStatus("1");
        scanConnectionMapper.update(updateConn);
        connection.setStatus("1");
        connection.setUpdateTime(new Date());
    }

    private void putUploadCounts(AjaxResult result, CyScanConnection connection)
    {
        int paperSlipCount = paperReimbUploadMapper.selectPendingByConnectionId(connection.getId()).size();
        int receiptCount = paperReceiptUploadMapper.selectPendingByConnectionId(connection.getId()).size();
        int attachmentCount = reimbAttachmentMapper.countByConnectionId(connection.getId());
        result.put("paperSlipCount", paperSlipCount);
        result.put("receiptCount", receiptCount);
        result.put("attachmentCount", attachmentCount);
        result.put("uploadCount", paperSlipCount + receiptCount + attachmentCount);
    }

    private AjaxResult uploadScannedAttachment(String connectionCode, MultipartFile file)
    {
        CyScanConnection connection = validateUpload(connectionCode, file);
        if (connection == null)
        {
            return error("连接无效，请重新扫码");
        }
        if (!isImageFile(file))
        {
            return error("附件仅支持图片文件");
        }
        if (reimbAttachmentMapper.countByConnectionId(connection.getId()) >= MAX_ATTACHMENT_COUNT)
        {
            return error("单个报销单最多上传9张附件");
        }

        try
        {
            String imageUrl = aliOssService.uploadFile(file, PAPER_COMPANY_ID, connection.getUserId());
            CyReimbAttachment attachment = new CyReimbAttachment();
            attachment.setId(IdUtils.fastSimpleUUID());
            attachment.setConnectionId(connection.getId());
            attachment.setCompanyId(PAPER_COMPANY_ID);
            attachment.setEmployeeId(connection.getUserId());
            attachment.setFileName(file.getOriginalFilename());
            attachment.setFileUrl(imageUrl);
            attachment.setFileSize(file.getSize());
            attachment.setSource("paper_scan");
            reimbAttachmentMapper.insert(attachment);
            touchConnection(connection);

            AjaxResult result = AjaxResult.success("附件上传成功");
            result.put("attachment", attachment);
            result.put("imageUrl", imageUrl);
            putUploadCounts(result, connection);
            return result;
        }
        catch (Exception e)
        {
            logger.error("纸质报销扫码附件上传失败", e);
            return error("上传失败：" + e.getMessage());
        }
    }

    private boolean isImageFile(MultipartFile file)
    {
        if (file == null || file.isEmpty())
        {
            return false;
        }
        String contentType = file.getContentType();
        if (StringUtils.isNotEmpty(contentType) && contentType.toLowerCase().startsWith("image/"))
        {
            return true;
        }
        String fileName = file.getOriginalFilename();
        if (StringUtils.isEmpty(fileName))
        {
            return false;
        }
        String lowerName = fileName.toLowerCase();
        return lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") || lowerName.endsWith(".png")
                || lowerName.endsWith(".gif") || lowerName.endsWith(".bmp") || lowerName.endsWith(".webp");
    }

    private Map<String, Object> recognizeReceipt(String imageUrl)
    {
        try
        {
            Map<String, Object> ocrResult = baiwangService.recognizeInvoice(imageUrl);
            return ocrResult != null ? ocrResult : new HashMap<>();
        }
        catch (Exception e)
        {
            logger.warn("纸质报销扫码单据OCR失败，按其他纸质票据保存: {}", e.getMessage());
            Map<String, Object> fallback = new HashMap<>();
            fallback.put("receiptType", "999");
            fallback.put("receiptIndustry", "2");
            fallback.put("invoiceNumber", generateNonInvoiceNumber());
            fallback.put("invoiceDate", new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
            fallback.put("ocrError", e.getMessage());
            return fallback;
        }
    }

    private CyReceiptInfo buildReceipt(CyScanConnection connection, String imageUrl, Map<String, Object> ocrResult,
                                       String receiptType, String invoiceNumber, boolean needVerify)
    {
        CyReceiptInfo receipt = new CyReceiptInfo();
        receipt.setId(IdUtils.fastSimpleUUID());
        receipt.setCompanyId(PAPER_COMPANY_ID);
        receipt.setEmployeeId(connection.getUserId());
        receipt.setEmployeeName(connection.getUserName());
        receipt.setCompanyName(PAPER_COMPANY_NAME);
        receipt.setDataSource(CyReceiptInfo.DATA_SOURCE_PAPER);
        receipt.setReceiptType(receiptType);
        receipt.setReceiptCategory(stringValue(ocrResult.get("receiptCategory")));
        receipt.setReceiptIndustry(defaultString(ocrResult.get("receiptIndustry"), "2"));
        receipt.setVerifyStatus(needVerify ? "0" : "3");
        receipt.setVerifyTime(needVerify ? null : new Date());
        receipt.setMailStatus(needVerify ? "0" : "1");
        receipt.setUseStatus("0");
        receipt.setInvoiceCode(stringValue(ocrResult.get("invoiceCode")));
        receipt.setInvoiceNumber(invoiceNumber);
        receipt.setInvoiceDate(parseDate(ocrResult.get("invoiceDate")));
        receipt.setAmount(toBigDecimal(ocrResult.get("amount")));
        receipt.setTaxAmount(toBigDecimal(ocrResult.get("taxAmount")));
        receipt.setTotalAmount(toBigDecimal(ocrResult.get("totalAmount")));
        receipt.setSellerName(stringValue(ocrResult.get("sellerName")));
        receipt.setBuyerName(stringValue(ocrResult.get("buyerName")));
        receipt.setInvoiceAddress(stringValue(ocrResult.get("invoiceAddress")));
        receipt.setImageUrl(imageUrl);
        receipt.setOcrData(JSONObject.toJSONString(ocrResult));
        receipt.setStatus("0");
        receipt.setCreateBy(connection.getUserId());
        receipt.setRemark("纸质报销扫码上传，连接码：" + connection.getConnectionCode());
        if (ocrResult.get("detailList") != null)
        {
            receipt.setDetailList(String.valueOf(ocrResult.get("detailList")));
        }
        if (ocrResult.get("detailCount") != null)
        {
            try
            {
                receipt.setDetailCount(Integer.valueOf(String.valueOf(ocrResult.get("detailCount"))));
            }
            catch (Exception ignored)
            {
            }
        }
        return receipt;
    }

    private Map<String, Object> verifyReceipt(CyReceiptInfo receipt, Map<String, Object> ocrResult)
    {
        try
        {
            Map<String, Object> validateResult = baiwangService.validateInvoice(
                    receipt.getInvoiceCode(),
                    receipt.getInvoiceNumber(),
                    stringValue(ocrResult.get("invoiceDate")),
                    amountForVerify(ocrResult),
                    stringValue(ocrResult.get("checkCode")),
                    stringValue(ocrResult.get("purchaserTaxNo")),
                    mapReceiptTypeToInvoiceType(receipt.getReceiptType()),
                    electricType(receipt.getReceiptType()));

            if (validateResult != null && Boolean.TRUE.equals(validateResult.get("success")))
            {
                receipt.setVerifyStatus("1");
            }
            else
            {
                receipt.setVerifyStatus("2");
            }
            receipt.setVerifyTime(new Date());
            return validateResult;
        }
        catch (Exception e)
        {
            logger.warn("纸质报销扫码单据验真失败，票据号: {}, {}", receipt.getInvoiceNumber(), e.getMessage());
            receipt.setVerifyStatus("2");
            receipt.setVerifyTime(new Date());
            Map<String, Object> validateResult = new HashMap<>();
            validateResult.put("success", false);
            validateResult.put("message", e.getMessage());
            return validateResult;
        }
    }

    private boolean needVerify(String receiptType)
    {
        return "1".equals(receiptType) || "2".equals(receiptType)
                || "3".equals(receiptType) || "4".equals(receiptType)
                || "5".equals(receiptType);
    }

    private String mapReceiptTypeToInvoiceType(String receiptType)
    {
        if ("1".equals(receiptType))
        {
            return "01";
        }
        if ("3".equals(receiptType))
        {
            return "10";
        }
        if ("4".equals(receiptType))
        {
            return "08";
        }
        if ("5".equals(receiptType))
        {
            return "07";
        }
        return "04";
    }

    private String electricType(String receiptType)
    {
        return ("3".equals(receiptType) || "4".equals(receiptType)) ? "1" : "";
    }

    private String amountForVerify(Map<String, Object> ocrResult)
    {
        String totalAmount = stringValue(ocrResult.get("totalAmount"));
        if (StringUtils.isNotEmpty(totalAmount))
        {
            return totalAmount;
        }
        String amount = stringValue(ocrResult.get("amount"));
        return StringUtils.isNotEmpty(amount) ? amount : "0";
    }

    private Date parseDate(Object value)
    {
        String date = stringValue(value);
        if (StringUtils.isEmpty(date))
        {
            return new Date();
        }
        try
        {
            return new SimpleDateFormat("yyyy-MM-dd").parse(date);
        }
        catch (Exception e)
        {
            return new Date();
        }
    }

    private BigDecimal toBigDecimal(Object value)
    {
        String text = stringValue(value);
        if (StringUtils.isEmpty(text))
        {
            return null;
        }
        try
        {
            return new BigDecimal(text);
        }
        catch (Exception e)
        {
            return null;
        }
    }

    private String defaultString(Object value, String defaultValue)
    {
        String text = stringValue(value);
        return StringUtils.isEmpty(text) ? defaultValue : text;
    }

    private String stringValue(Object value)
    {
        return value == null ? null : String.valueOf(value);
    }

    private String generateNonInvoiceNumber()
    {
        return "NF" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()) + (int)(Math.random() * 9000 + 1000);
    }
}
