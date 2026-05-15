package com.ruoyi.web.controller.mobile;

import com.alibaba.fastjson.JSONObject;
import com.ruoyi.chengyun.domain.CyMemberInfoBasic;
import com.ruoyi.chengyun.domain.CyCompanyInfoBasic;
import com.ruoyi.chengyun.domain.CyReceiptInfo;
import com.ruoyi.chengyun.domain.MobileAuthSession;
import com.ruoyi.chengyun.service.ICyMemberInfoBasicService;
import com.ruoyi.chengyun.service.ICyCompanyInfoBasicService;
import com.ruoyi.chengyun.service.ICyReceiptInfoService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.common.utils.file.AliOssService;
import com.ruoyi.common.utils.BaiwangService;
import com.ruoyi.system.service.ISysDictTypeService;
import com.ruoyi.framework.interceptor.MobileAuthInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 移动端票据识别Controller
 * 
 * @author ruoyi
 */
@Controller
@RequestMapping("/mobile/receipt")
public class MobileReceiptController extends BaseController
{
    @Autowired
    private AliOssService aliOssService;
    
    @Autowired
    private ICyMemberInfoBasicService memberInfoService;
    
    @Autowired
    private ICyCompanyInfoBasicService companyInfoService;
    
    @Autowired
    private ICyReceiptInfoService receiptInfoService;
    
    @Autowired
    private BaiwangService baiwangService;
    
    @Autowired
    private ISysDictTypeService dictTypeService;

    /**
     * 上传票据图片到OSS
     */
    @PostMapping("/upload")
    @ResponseBody
    public AjaxResult uploadReceipt(
        @RequestParam("file") MultipartFile file,
        @RequestParam("employeeId") String employeeId)
    {
        try
        {
            // 根据员工ID查询公司信息
            if (StringUtils.isEmpty(employeeId))
            {
                return AjaxResult.error("员工ID不能为空");
            }
            
            CyMemberInfoBasic member = memberInfoService.selectMemberByMemberId(employeeId);
            if (member == null || StringUtils.isEmpty(member.getBelongCompanyId()))
            {
                return AjaxResult.error("未找到员工信息或公司信息");
            }
            
            String companyId = member.getBelongCompanyId();
            String companyName = "";
            CyCompanyInfoBasic company = companyInfoService.selectCompanyById(companyId);
            if (company != null)
            {
                companyName = company.getCompanyName();
            }
            
            // 1. 上传图片到OSS
            String imageUrl = aliOssService.uploadFile(file, companyId, employeeId);
            
            // 2. 调用百望云OCR识别接口
            Map<String, Object> ocrResult = baiwangService.recognizeInvoice(imageUrl);
            String receiptType = (String) ocrResult.get("receiptType");

            if (requiresSaveConfirm(receiptType))
            {
                Map<String, Object> responseData = buildResponseData(null, imageUrl, ocrResult, null);
                responseData.put("requireConfirm", true);
                responseData.put("saved", false);
                responseData.put("imageUrl", imageUrl);
                responseData.put("ocrData", ocrResult);
                return AjaxResult.success("识别完成，请确认是否保存", responseData);
            }

            Map<String, Object> responseData = saveRecognizedReceipt(member, companyName, employeeId, imageUrl, ocrResult);
            responseData.put("requireConfirm", false);
            responseData.put("saved", true);
            return AjaxResult.success("上传成功", responseData);
        }
        catch (Exception e)
        {
            logger.error("票据上传失败", e);
            return AjaxResult.error("上传失败：" + e.getMessage());
        }
    }

    /**
     * 员工确认保存识别为其他类型的票据
     */
    @PostMapping("/confirmSave")
    @ResponseBody
    public AjaxResult confirmSaveReceipt(@RequestBody Map<String, Object> params)
    {
        try
        {
            String employeeId = params.get("employeeId") == null ? null : params.get("employeeId").toString();
            String imageUrl = params.get("imageUrl") == null ? null : params.get("imageUrl").toString();
            Object ocrDataObj = params.get("ocrData");

            if (StringUtils.isEmpty(employeeId))
            {
                return AjaxResult.error("员工ID不能为空");
            }
            if (StringUtils.isEmpty(imageUrl))
            {
                return AjaxResult.error("票据图片不能为空");
            }
            if (!(ocrDataObj instanceof Map))
            {
                return AjaxResult.error("识别结果不能为空");
            }

            CyMemberInfoBasic member = memberInfoService.selectMemberByMemberId(employeeId);
            if (member == null || StringUtils.isEmpty(member.getBelongCompanyId()))
            {
                return AjaxResult.error("未找到员工信息或公司信息");
            }

            String companyName = "";
            CyCompanyInfoBasic company = companyInfoService.selectCompanyById(member.getBelongCompanyId());
            if (company != null)
            {
                companyName = company.getCompanyName();
            }

            @SuppressWarnings("unchecked")
            Map<String, Object> ocrResult = new HashMap<>((Map<String, Object>) ocrDataObj);
            String receiptType = (String) ocrResult.get("receiptType");
            if (!requiresSaveConfirm(receiptType))
            {
                return AjaxResult.error("该票据类型无需确认保存");
            }

            Map<String, Object> responseData = saveRecognizedReceipt(member, companyName, employeeId, imageUrl, ocrResult);
            responseData.put("requireConfirm", false);
            responseData.put("saved", true);
            return AjaxResult.success("保存成功", responseData);
        }
        catch (Exception e)
        {
            logger.error("确认保存票据失败", e);
            return AjaxResult.error("保存失败：" + e.getMessage());
        }
    }

    private Map<String, Object> saveRecognizedReceipt(CyMemberInfoBasic member, String companyName, String employeeId,
                                                       String imageUrl, Map<String, Object> ocrResult)
    {
        String receiptType = (String) ocrResult.get("receiptType");
        String invoiceNumber = (String) ocrResult.get("invoiceNumber");
        boolean autoSaveType = isAutoSaveReceiptType(receiptType);

        if (autoSaveType)
        {
            if (StringUtils.isEmpty(invoiceNumber))
            {
                throw new IllegalArgumentException("未识别到发票号码，请重新上传清晰票据");
            }
            CyReceiptInfo existReceipt = receiptInfoService.selectByInvoiceNumber(invoiceNumber);
            if (existReceipt != null)
            {
                throw new IllegalArgumentException("该发票已上传，发票号码：" + invoiceNumber);
            }
        }

        CyReceiptInfo receiptInfo = buildReceiptInfo(member, companyName, employeeId, imageUrl, ocrResult, autoSaveType);
        int result = receiptInfoService.insertCyReceiptInfo(receiptInfo);
        if (result <= 0)
        {
            throw new IllegalStateException("保存票据信息失败");
        }

        Map<String, Object> validateResult = null;
        if (autoSaveType)
        {
            validateResult = validateAndUpdateReceipt(receiptInfo, ocrResult);
        }

        return buildResponseData(receiptInfo, imageUrl, ocrResult, validateResult);
    }

    private CyReceiptInfo buildReceiptInfo(CyMemberInfoBasic member, String companyName, String employeeId,
                                           String imageUrl, Map<String, Object> ocrResult, boolean autoSaveType)
    {
        String receiptType = (String) ocrResult.get("receiptType");

        CyReceiptInfo receiptInfo = new CyReceiptInfo();
        receiptInfo.setId(IdUtils.fastSimpleUUID());
        receiptInfo.setCompanyId(member.getBelongCompanyId());
        receiptInfo.setEmployeeId(employeeId);
        receiptInfo.setEmployeeName(member.getName());
        receiptInfo.setCompanyName(companyName);
        receiptInfo.setDataSource(CyReceiptInfo.DATA_SOURCE_EMPLOYEE);
        receiptInfo.setReceiptType(receiptType);
        receiptInfo.setReceiptCategory((String) ocrResult.get("receiptCategory"));
        receiptInfo.setReceiptIndustry((String) ocrResult.get("receiptIndustry"));
        receiptInfo.setVerifyStatus(autoSaveType ? "0" : "3");
        receiptInfo.setMailStatus("0");
        receiptInfo.setImageUrl(imageUrl);
        receiptInfo.setStatus("0");

        if (autoSaveType)
        {
            receiptInfo.setInvoiceCode((String) ocrResult.get("invoiceCode"));
            receiptInfo.setInvoiceNumber((String) ocrResult.get("invoiceNumber"));
            parseAndSetInvoiceDate(receiptInfo, ocrResult.get("invoiceDate"));
            receiptInfo.setSellerName((String) ocrResult.get("sellerName"));
            receiptInfo.setBuyerName((String) ocrResult.get("buyerName"));
            receiptInfo.setInvoiceAddress((String) ocrResult.get("invoiceAddress"));

            if (ocrResult.containsKey("detailList"))
            {
                receiptInfo.setDetailList((String) ocrResult.get("detailList"));
            }
            if (ocrResult.containsKey("detailCount") && ocrResult.get("detailCount") != null)
            {
                receiptInfo.setDetailCount(Integer.parseInt(ocrResult.get("detailCount").toString()));
            }
        }
        else
        {
            receiptInfo.setInvoiceNumber(generateNonInvoiceNumber());
            receiptInfo.setInvoiceDate(new Date());
            logger.info("其他票据确认保存，生成编号: {}", receiptInfo.getInvoiceNumber());
        }

        setAmountFields(receiptInfo, ocrResult);

        JSONObject ocrData = new JSONObject(ocrResult);
        receiptInfo.setOcrData(ocrData.toJSONString());
        return receiptInfo;
    }

    private void parseAndSetInvoiceDate(CyReceiptInfo receiptInfo, Object invoiceDateObj)
    {
        if (invoiceDateObj == null)
        {
            return;
        }

        try
        {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            receiptInfo.setInvoiceDate(sdf.parse(invoiceDateObj.toString()));
        }
        catch (Exception e)
        {
            logger.warn("解析开票日期失败: {}", invoiceDateObj);
        }
    }

    private void setAmountFields(CyReceiptInfo receiptInfo, Map<String, Object> ocrResult)
    {
        if (ocrResult.get("amount") != null)
        {
            receiptInfo.setAmount(new BigDecimal(ocrResult.get("amount").toString()));
        }
        if (ocrResult.get("taxAmount") != null)
        {
            receiptInfo.setTaxAmount(new BigDecimal(ocrResult.get("taxAmount").toString()));
        }
        if (ocrResult.get("totalAmount") != null)
        {
            receiptInfo.setTotalAmount(new BigDecimal(ocrResult.get("totalAmount").toString()));
        }
    }

    private Map<String, Object> validateAndUpdateReceipt(CyReceiptInfo receiptInfo, Map<String, Object> ocrResult)
    {
        Map<String, Object> validateResult = null;
        String receiptType = receiptInfo.getReceiptType();
        String invoiceNumber = receiptInfo.getInvoiceNumber();

        try
        {
            logger.info("检测到发票类型，开始自动验真，票据类型: {}, 发票号码: {}", receiptType, invoiceNumber);

            validateResult = baiwangService.validateInvoice(
                (String) ocrResult.get("invoiceCode"),
                invoiceNumber,
                (String) ocrResult.get("invoiceDate"),
                ocrResult.get("totalAmount").toString(),
                (String) ocrResult.get("checkCode"),
                (String) ocrResult.get("purchaserTaxNo"),
                mapReceiptTypeToInvoiceType(receiptType),
                ""
            );

            if (validateResult != null && Boolean.TRUE.equals(validateResult.get("success")))
            {
                receiptInfo.setVerifyStatus("1");
            }
            else
            {
                receiptInfo.setVerifyStatus("2");
            }
            receiptInfoService.updateCyReceiptInfo(receiptInfo);
        }
        catch (Exception e)
        {
            logger.error("发票验真失败，票据类型: {}, 发票号码: {}", receiptType, invoiceNumber, e);
            receiptInfo.setVerifyStatus("2");
            receiptInfoService.updateCyReceiptInfo(receiptInfo);
        }

        return validateResult;
    }

    private Map<String, Object> buildResponseData(CyReceiptInfo receiptInfo, String imageUrl, Map<String, Object> ocrResult,
                                                  Map<String, Object> validateResult)
    {
        Map<String, Object> responseData = new HashMap<>();
        if (receiptInfo != null)
        {
            responseData.put("id", receiptInfo.getId());
            responseData.put("invoiceNumber", receiptInfo.getInvoiceNumber());
            responseData.put("verifyStatus", receiptInfo.getVerifyStatus());
        }
        responseData.put("imageUrl", imageUrl);
        responseData.putAll(ocrResult);
        if (validateResult != null)
        {
            responseData.put("validateResult", validateResult);
        }
        return responseData;
    }

    private boolean requiresSaveConfirm(String receiptType)
    {
        return !isAutoSaveReceiptType(receiptType);
    }

    private boolean isAutoSaveReceiptType(String receiptType)
    {
        return "1".equals(receiptType) || "2".equals(receiptType) || "3".equals(receiptType)
            || "4".equals(receiptType) || "5".equals(receiptType) || "6".equals(receiptType);
    }

    private String generateNonInvoiceNumber()
    {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String dateStr = sdf.format(new Date());
        String randomNum = String.format("%04d", (int)(Math.random() * 10000));
        return "NF" + dateStr + randomNum;
    }
    
    /**
     * 模拟OCR识别（后续替换为真实OCR接口）
     */
    private Map<String, Object> simulateOcrRecognition()
    {
        Map<String, Object> result = new HashMap<>();
        
        // 生成随机发票号码（8位数字）
        String invoiceNumber = String.format("%08d", (int)(Math.random() * 100000000));
        
        result.put("receiptType", "1");           // 票据类型：增值税专用发票
        result.put("receiptCategory", "1");       // 票据分类：交通费
        result.put("invoiceCode", "011001900111"); // 发票代码
        result.put("invoiceNumber", invoiceNumber); // 发票号码
        result.put("invoiceDate", "2026-04-23");  // 开票日期
        result.put("amount", "1000.00");          // 金额
        result.put("taxAmount", "60.00");         // 税额
        result.put("totalAmount", "1060.00");     // 价税合计
        result.put("sellerName", "测试供应商有限公司"); // 销方名称
        result.put("buyerName", "测试购买方公司");   // 购方名称
        result.put("invoiceAddress", "北京市朝阳区xxx路xxx号"); // 发票地址
        
        return result;
    }

    /**
     * 批量上传票据图片
     */
    @PostMapping("/batchUpload")
    @ResponseBody
    public AjaxResult batchUploadReceipts(
        @RequestParam("files") MultipartFile[] files,
        @RequestParam("employeeId") String employeeId)
    {
        try
        {
            // 根据员工ID查询公司信息
            if (StringUtils.isEmpty(employeeId))
            {
                return AjaxResult.error("员工ID不能为空");
            }
            
            CyMemberInfoBasic member = memberInfoService.selectMemberByMemberId(employeeId);
            if (member == null || StringUtils.isEmpty(member.getBelongCompanyId()))
            {
                return AjaxResult.error("未找到员工信息或公司信息");
            }
            
            String companyId = member.getBelongCompanyId();
            String[] urls = aliOssService.uploadFiles(files, companyId, employeeId);
            return AjaxResult.success("上传成功", urls);
        }
        catch (Exception e)
        {
            logger.error("批量票据上传失败", e);
            return AjaxResult.error("上传失败：" + e.getMessage());
        }
    }

    /**
     * 查询票夹列表
     */
    @GetMapping("/list")
    @ResponseBody
    public AjaxResult getReceiptList(@RequestParam(value = "employeeId", required = false) String employeeId,
                                      @RequestParam(value = "useStatus", required = false) String useStatus)
    {
        try
        {
            if (StringUtils.isEmpty(employeeId))
            {
                return AjaxResult.error("员工ID不能为空");
            }
            
            // 构建查询条件
            CyReceiptInfo queryParam = new CyReceiptInfo();
            queryParam.setEmployeeId(employeeId);
            queryParam.setDataSource(CyReceiptInfo.DATA_SOURCE_EMPLOYEE);
            queryParam.setStatus("0");  // 只查询正常状态的票据
            
            // 如果指定了筛选条件
            if (StringUtils.isNotEmpty(useStatus))
            {
                if ("2".equals(useStatus)) {
                    // 已报销：useStatus = "2"
                    queryParam.setUseStatus("2");
                } else if ("abnormal".equals(useStatus)) {
                    // 异常票据：查询验真失败的票据
                    queryParam.setVerifyStatus("2");
                } else {
                    // 待报销：useStatus in ("0", "1", "3", "4")
                    // 这里需要特殊处理，因为MyBatis不支持直接IN查询
                    // 暂时先不设置useStatus，让前端过滤
                }
            }
            
            List<CyReceiptInfo> receiptList = receiptInfoService.selectCyReceiptInfoList(queryParam);
            
            // 统计各状态数量
            CyReceiptInfo allQuery = new CyReceiptInfo();
            allQuery.setEmployeeId(employeeId);
            allQuery.setDataSource(CyReceiptInfo.DATA_SOURCE_EMPLOYEE);
            allQuery.setStatus("0");
            List<CyReceiptInfo> allReceipts = receiptInfoService.selectCyReceiptInfoList(allQuery);
            
            Map<String, Object> stats = new HashMap<>();
            // 待报销：useStatus in ("0", "1", "3", "4")
            stats.put("pending", allReceipts.stream()
                .filter(r -> "0".equals(r.getUseStatus()) || "1".equals(r.getUseStatus()) || 
                            "3".equals(r.getUseStatus()) || "4".equals(r.getUseStatus()))
                .count());
            // 已报销：useStatus = "2"
            stats.put("used", allReceipts.stream().filter(r -> "2".equals(r.getUseStatus())).count());
            // 异常票据：verifyStatus = "2"
            stats.put("abnormal", allReceipts.stream().filter(r -> "2".equals(r.getVerifyStatus())).count());
            stats.put("total", allReceipts.size());
            
            Map<String, Object> result = new HashMap<>();
            result.put("list", receiptList);
            result.put("stats", stats);
            
            return AjaxResult.success(result);
        }
        catch (Exception e)
        {
            logger.error("查询票据列表失败", e);
            return AjaxResult.error("查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 查询票据详情
     */
    @GetMapping("/detail")
    public String detail(@RequestParam("id") String id, org.springframework.ui.ModelMap mmap)
    {
        mmap.put("receiptId", id);
        return "mobile/receipt-detail";
    }
    
    /**
     * 获取票据详情数据
     */
    @GetMapping("/detailData")
    @ResponseBody
    public AjaxResult getReceiptDetail(@RequestParam("id") String id)
    {
        try
        {
            if (StringUtils.isEmpty(id))
            {
                return AjaxResult.error("票据ID不能为空");
            }
            
            CyReceiptInfo receiptInfo = receiptInfoService.selectCyReceiptInfoById(id);
            if (!isEmployeeReceipt(receiptInfo))
            {
                return AjaxResult.error("未找到票据信息");
            }
            
            // 解析OCR数据
            Map<String, Object> detailData = new HashMap<>();
            detailData.put("basic", receiptInfo);
            
            if (StringUtils.isNotEmpty(receiptInfo.getOcrData())) {
                JSONObject ocrData = JSONObject.parseObject(receiptInfo.getOcrData());
                detailData.put("ocrData", ocrData);
            }
            
            // 解析发票明细
            if (StringUtils.isNotEmpty(receiptInfo.getDetailList())) {
                detailData.put("detailList", JSONObject.parseArray(receiptInfo.getDetailList()));
            }
            
            return AjaxResult.success(detailData);
        }
        catch (Exception e)
        {
            logger.error("查询票据详情失败", e);
            return AjaxResult.error("查询失败：" + e.getMessage());
        }
    }
    
    /**
     * 手动触发发票验真
     */
    @PostMapping("/validate")
    @ResponseBody
    public AjaxResult validateInvoice(@RequestParam("receiptId") String receiptId)
    {
        try
        {
            if (StringUtils.isEmpty(receiptId))
            {
                return AjaxResult.error("票据ID不能为空");
            }
            
            // 查询票据信息
            CyReceiptInfo receiptInfo = receiptInfoService.selectCyReceiptInfoById(receiptId);
            if (!isEmployeeReceipt(receiptInfo))
            {
                return AjaxResult.error("未找到票据信息");
            }
            
            // 检查是否为发票类型（包括火车票和机票）
            String receiptType = receiptInfo.getReceiptType();
            boolean isTrainTicket = "5".equals(receiptType);
            boolean isFlightTicket = "6".equals(receiptType);
            boolean isTransportTicket = isTrainTicket || isFlightTicket;
            
            // 检查是否为支持的发票类型（增值税发票或交通类票据）
            boolean isSupportedType = "1".equals(receiptType) || "2".equals(receiptType) || 
                                     "3".equals(receiptType) || "4".equals(receiptType) ||
                                     isTransportTicket;
            
            if (!isSupportedType) {
                return AjaxResult.error("该票据类型不支持验真");
            }

            Date now = new Date();
            Date verifyTime = receiptInfo.getVerifyTime();
            if (verifyTime != null && now.getTime() - verifyTime.getTime() < 60 * 60 * 1000L)
            {
                return AjaxResult.error("该发票每小时最多验真一次，请稍后再试");
            }

            // 解析OCR数据获取校验码等信息
            JSONObject ocrData = JSONObject.parseObject(receiptInfo.getOcrData());
            String checkCode = ocrData.getString("checkCode");
            String purchaserTaxNo = ocrData.getString("purchaserTaxNo");
            
            if (StringUtils.isEmpty(checkCode))
            {
                return AjaxResult.error("缺少校验码，无法验真");
            }
            
            // 调用验真接口
            Map<String, Object> validateResult = baiwangService.validateInvoice(
                receiptInfo.getInvoiceCode(),
                receiptInfo.getInvoiceNumber(),
                new SimpleDateFormat("yyyy-MM-dd").format(receiptInfo.getInvoiceDate()),
                receiptInfo.getTotalAmount().toString(),
                checkCode,
                purchaserTaxNo,
                mapReceiptTypeToInvoiceType(receiptType),
                ""
            );
            
            // 更新验证状态
            if (Boolean.TRUE.equals(validateResult.get("success"))) {
                receiptInfo.setVerifyStatus("1");  // 已验证
            } else {
                receiptInfo.setVerifyStatus("2");  // 验证失败
            }
            receiptInfo.setVerifyTime(now);
            receiptInfoService.updateCyReceiptInfo(receiptInfo);
            
            // 保存验真结果到OCR数据中
            ocrData.put("validateResult", validateResult);
            receiptInfo.setOcrData(ocrData.toJSONString());
            receiptInfoService.updateCyReceiptInfo(receiptInfo);
            
            return AjaxResult.success("验真完成", validateResult);
        }
        catch (Exception e)
        {
            logger.error("发票验真失败", e);
            return AjaxResult.error("验真失败：" + e.getMessage());
        }
    }

    /**
     * 删除验真失败票据
     */
    @PostMapping("/deleteFailed")
    @ResponseBody
    public AjaxResult deleteFailedReceipt(@RequestParam("receiptId") String receiptId)
    {
        try
        {
            if (StringUtils.isEmpty(receiptId))
            {
                return AjaxResult.error("票据ID不能为空");
            }

            CyReceiptInfo receiptInfo = receiptInfoService.selectCyReceiptInfoById(receiptId);
            if (!isEmployeeReceipt(receiptInfo) || "1".equals(receiptInfo.getStatus()))
            {
                return AjaxResult.error("票据不存在");
            }

            if (!"2".equals(receiptInfo.getVerifyStatus()))
            {
                return AjaxResult.error("仅验真失败的发票允许删除");
            }

            receiptInfo.setStatus("1");
            receiptInfo.setUpdateTime(new Date());
            receiptInfoService.updateCyReceiptInfo(receiptInfo);
            return AjaxResult.success("删除成功");
        }
        catch (Exception e)
        {
            logger.error("删除验真失败票据失败: receiptId={}", receiptId, e);
            return AjaxResult.error("删除失败：" + e.getMessage());
        }
    }

    /**
     * 映射系统票据类型到百望云发票类型
     * 
     * @param receiptType 系统票据类型（1-增值税专用发票, 2-增值税普通发票, 3-增值税电子普通发票, 4-增值税电子专用发票, 5-火车票, 6-机票）
     * @return 百望云发票类型代码
     */
    private String mapReceiptTypeToInvoiceType(String receiptType)
    {
        if (receiptType == null) {
            return "04";  // 默认为增值税普通发票
        }
        
        switch (receiptType) {
            case "1": return "01";   // 增值税专用发票
            case "2": return "04";   // 增值税普通发票
            case "3": return "10";   // 增值税电子普通发票
            case "4": return "08";   // 增值税电子专用发票
            
            // 交通类票据
            case "5": return "07";   // 火车票（铁路电子客票）
            case "6": return "06";   // 机票（航空运输电子客票行程单）
            
            default: return "04";    // 默认增值税普通发票
        }
    }

    private boolean isEmployeeReceipt(CyReceiptInfo receiptInfo)
    {
        if (receiptInfo == null || !CyReceiptInfo.DATA_SOURCE_EMPLOYEE.equals(receiptInfo.getDataSource()))
        {
            return false;
        }
        Object sessionObj = getRequest().getAttribute(MobileAuthInterceptor.MOBILE_SESSION_ATTRIBUTE);
        if (!(sessionObj instanceof MobileAuthSession))
        {
            return true;
        }
        MobileAuthSession session = (MobileAuthSession) sessionObj;
        return session.getEmployeeId().equals(receiptInfo.getEmployeeId());
    }
    
    /**
     * 获取报销类型字典（用于移动端）
     */
    @GetMapping("/getDictTypes")
    @ResponseBody
    public AjaxResult getReimbTypes()
    {
        try
        {
            // 查询 cl_reimb_type 字典
            List<SysDictData> dictList = dictTypeService.selectDictDataByType("cl_reimb_type");
            
            // 只返回需要的字段
            List<Map<String, String>> result = new java.util.ArrayList<>();
            for (SysDictData dict : dictList)
            {
                if ("0".equals(dict.getStatus()))  // 只返回启用的字典项
                {
                    Map<String, String> item = new HashMap<>();
                    item.put("dictLabel", dict.getDictLabel());
                    item.put("dictValue", dict.getDictValue());
                    item.put("remark", dict.getRemark() != null ? dict.getRemark() : "");
                    result.add(item);
                }
            }
            
            return AjaxResult.success(result);
        }
        catch (Exception e)
        {
            logger.error("获取报销类型字典失败", e);
            return AjaxResult.error("获取报销类型失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取指定类型的字典数据（通用接口）
     */
    @GetMapping("/getDictData")
    @ResponseBody
    public AjaxResult getDictData(@RequestParam String dictType)
    {
        try
        {
            if (StringUtils.isEmpty(dictType))
            {
                return AjaxResult.error("字典类型不能为空");
            }
            
            // 查询字典数据
            List<SysDictData> dictList = dictTypeService.selectDictDataByType(dictType);
            
            // 只返回启用的字典项
            List<Map<String, String>> result = new java.util.ArrayList<>();
            for (SysDictData dict : dictList)
            {
                if ("0".equals(dict.getStatus()))
                {
                    Map<String, String> item = new HashMap<>();
                    item.put("dictLabel", dict.getDictLabel());
                    item.put("dictValue", dict.getDictValue());
                    item.put("remark", dict.getRemark() != null ? dict.getRemark() : "");
                    result.add(item);
                }
            }
            
            return AjaxResult.success(result);
        }
        catch (Exception e)
        {
            logger.error("获取字典数据失败: dictType={}", dictType, e);
            return AjaxResult.error("获取字典数据失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取员工信息（包含企业ID）
     */
    @GetMapping("/getMemberInfo")
    @ResponseBody
    public AjaxResult getMemberInfo(@RequestParam String memberId)
    {
        try
        {
            if (StringUtils.isEmpty(memberId))
            {
                return AjaxResult.error("员工ID不能为空");
            }
            
            CyMemberInfoBasic member = memberInfoService.selectMemberByMemberId(memberId);
            if (member == null)
            {
                return AjaxResult.error("未找到员工信息");
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("memberId", member.getId());  // 注意：字段名是id，不是memberId
            result.put("memberName", member.getName());  // 注意：字段名是name，不是memberName
            result.put("companyId", member.getBelongCompanyId());
            
            // 查询企业名称
            if (StringUtils.isNotEmpty(member.getBelongCompanyId()))
            {
                CyCompanyInfoBasic company = companyInfoService.selectCompanyById(member.getBelongCompanyId());
                if (company != null)
                {
                    result.put("companyName", company.getCompanyName());
                }
            }
            
            return AjaxResult.success(result);
        }
        catch (Exception e)
        {
            logger.error("获取员工信息失败", e);
            return AjaxResult.error("获取失败：" + e.getMessage());
        }
    }
}
