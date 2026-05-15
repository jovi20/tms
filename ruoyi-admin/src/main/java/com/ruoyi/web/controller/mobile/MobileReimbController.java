package com.ruoyi.web.controller.mobile;

import com.alibaba.fastjson.JSONObject;
import com.ruoyi.chengyun.domain.CyMemberInfoBasic;
import com.ruoyi.chengyun.domain.ClientCompanyConfig;
import com.ruoyi.chengyun.domain.CyCompanyTravelCategory;
import com.ruoyi.chengyun.domain.CyReceiptInfo;
import com.ruoyi.chengyun.domain.CyCompanyPolicyCityLimit;
import com.ruoyi.chengyun.domain.CyCompanyPolicyCityRel;
import com.ruoyi.chengyun.domain.CyReimbApplication;
import com.ruoyi.chengyun.domain.CyReimbCategoryDetail;
import com.ruoyi.chengyun.domain.CyCompanyInfoBasic;
import com.ruoyi.chengyun.domain.CyReimbTripInfo;
import com.ruoyi.chengyun.domain.CyReimbLodgingInfo;
import com.ruoyi.chengyun.domain.CyBankBranchMatch;
import com.ruoyi.chengyun.domain.CyReimbAttachment;
import com.ruoyi.chengyun.domain.MobileAuthSession;
import com.ruoyi.chengyun.service.ICyReimbProcessLogService;
import com.ruoyi.chengyun.service.ICyReimbTripInfoService;
import com.ruoyi.chengyun.service.ICyReimbLodgingInfoService;
import com.ruoyi.chengyun.service.ICyBankBranchService;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.chengyun.service.ICyMemberInfoBasicService;
import com.ruoyi.chengyun.mapper.CyCompanyTravelCategoryMapper;
import com.ruoyi.chengyun.service.ICyReceiptInfoService;
import com.ruoyi.system.service.ISysDictTypeService;
import com.ruoyi.chengyun.mapper.CyCompanyPolicyCityLimitMapper;
import com.ruoyi.chengyun.mapper.CyCompanyPolicyCityRelMapper;
import com.ruoyi.chengyun.mapper.CyReimbApplicationMapper;
import com.ruoyi.chengyun.mapper.CyReimbCategoryDetailMapper;
import com.ruoyi.chengyun.mapper.CyReceiptInfoMapper;
import com.ruoyi.chengyun.mapper.ClientCompanyConfigMapper;
import com.ruoyi.chengyun.mapper.CyReimbAttachmentMapper;
import com.ruoyi.chengyun.service.ICyCompanyInfoBasicService;
import com.ruoyi.common.utils.file.AliOssService;
import com.ruoyi.framework.interceptor.MobileAuthInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.math.BigDecimal;

/**
 * 移动端报销Controller
 *
 * @author ruoyi
 */
@Controller
@Anonymous
@RequestMapping("/mobile/reimb")
public class MobileReimbController extends BaseController
{
    private static final String TRAVEL_CATEGORY_DICT_TYPE = "cl_reimb_category";

    @Autowired
    private ICyMemberInfoBasicService memberInfoService;

    @Autowired
    private CyCompanyTravelCategoryMapper travelCategoryMapper;

    @Autowired
    private ISysDictTypeService dictTypeService;

    @Autowired
    private ICyReceiptInfoService receiptInfoService;

    @Autowired
    private CyCompanyPolicyCityLimitMapper cityLimitMapper;

    @Autowired
    private CyCompanyPolicyCityRelMapper cityRelMapper;

    @Autowired
    private CyReimbApplicationMapper reimbApplicationMapper;

    @Autowired
    private CyReimbCategoryDetailMapper reimbCategoryDetailMapper;

    @Autowired
    private CyReceiptInfoMapper receiptInfoMapper;

    @Autowired
    private ICyCompanyInfoBasicService companyInfoService;

    @Autowired
    private ICyReimbProcessLogService processLogService;

    @Autowired
    private ICyReimbTripInfoService tripInfoService;

    @Autowired
    private ICyReimbLodgingInfoService lodgingInfoService;

    @Autowired
    private ICyBankBranchService bankBranchService;

    @Autowired
    private ClientCompanyConfigMapper companyConfigMapper;

    @Autowired
    private CyReimbAttachmentMapper reimbAttachmentMapper;

    @Autowired
    private AliOssService aliOssService;

    private static final int MAX_ATTACHMENT_COUNT = 9;

    /**
     * 差旅报销页面
     */
    @GetMapping("/create")
    public String createTravel(@RequestParam(value = "type", required = false) String type)
    {
        if (StringUtils.isEmpty(type) || "travel".equals(type) || "1".equals(type))
        {
            return "redirect:/mobile/travel-apply";
        }
        return "redirect:/mobile/submit";
    }

    @PostMapping("/uploadAttachment")
    @ResponseBody
    public AjaxResult uploadAttachment(@RequestParam("file") MultipartFile file,
                                       @RequestParam("employeeId") String employeeId,
                                       @RequestParam("uploadToken") String uploadToken,
                                       @RequestParam(value = "applicationId", required = false) String applicationId)
    {
        try
        {
            if (StringUtils.isEmpty(employeeId))
            {
                return AjaxResult.error("员工ID不能为空");
            }
            if (StringUtils.isEmpty(uploadToken) && StringUtils.isEmpty(applicationId))
            {
                return AjaxResult.error("附件上传标识不能为空");
            }
            if (!isImageFile(file))
            {
                return AjaxResult.error("附件仅支持图片文件");
            }

            CyMemberInfoBasic memberInfo = memberInfoService.selectMemberByMemberId(employeeId);
            if (memberInfo == null || StringUtils.isEmpty(memberInfo.getBelongCompanyId()))
            {
                return AjaxResult.error("未找到员工或企业信息");
            }
            if (StringUtils.isNotEmpty(applicationId))
            {
                CyReimbApplication application = reimbApplicationMapper.selectCyReimbApplicationById(applicationId);
                if (application == null || !employeeId.equals(application.getEmployeeId()))
                {
                    return AjaxResult.error("报销单不存在或无权操作");
                }
                if (!isAttachmentEditable(application))
                {
                    return AjaxResult.error("当前状态不允许修改附件");
                }
            }
            if (reimbAttachmentMapper.countByApplicationOrToken(applicationId, uploadToken) >= MAX_ATTACHMENT_COUNT)
            {
                return AjaxResult.error("单个报销单最多上传9张附件");
            }

            String companyId = memberInfo.getBelongCompanyId();
            String fileUrl = aliOssService.uploadFile(file, companyId, employeeId);
            CyReimbAttachment attachment = new CyReimbAttachment();
            attachment.setId(IdUtils.fastSimpleUUID());
            attachment.setApplicationId(StringUtils.isNotEmpty(applicationId) ? applicationId : null);
            attachment.setUploadToken(uploadToken);
            attachment.setCompanyId(companyId);
            attachment.setEmployeeId(employeeId);
            attachment.setFileName(file.getOriginalFilename());
            attachment.setFileUrl(fileUrl);
            attachment.setFileSize(file.getSize());
            attachment.setSource("employee");
            reimbAttachmentMapper.insert(attachment);
            return AjaxResult.success(attachment);
        }
        catch (Exception e)
        {
            logger.error("报销附件上传失败", e);
            return AjaxResult.error("上传失败：" + e.getMessage());
        }
    }

    @PostMapping("/deleteAttachment")
    @ResponseBody
    public AjaxResult deleteAttachment(@RequestParam("id") String id,
                                       @RequestParam("employeeId") String employeeId)
    {
        try
        {
            CyReimbAttachment attachment = reimbAttachmentMapper.selectById(id);
            if (attachment == null || !"0".equals(attachment.getDelFlag()))
            {
                return AjaxResult.error("附件不存在");
            }
            if (!employeeId.equals(attachment.getEmployeeId()))
            {
                return AjaxResult.error("无权删除该附件");
            }
            if (StringUtils.isNotEmpty(attachment.getApplicationId()))
            {
                CyReimbApplication application = reimbApplicationMapper.selectCyReimbApplicationById(attachment.getApplicationId());
                if (!isAttachmentEditable(application))
                {
                    return AjaxResult.error("当前状态不允许删除附件");
                }
            }
            reimbAttachmentMapper.softDeleteById(id);
            return AjaxResult.success("删除成功");
        }
        catch (Exception e)
        {
            logger.error("删除报销附件失败", e);
            return AjaxResult.error("删除失败：" + e.getMessage());
        }
    }

    @GetMapping("/listAttachments")
    @ResponseBody
    public AjaxResult listAttachments(@RequestParam(value = "applicationId", required = false) String applicationId,
                                      @RequestParam(value = "uploadToken", required = false) String uploadToken)
    {
        if (StringUtils.isNotEmpty(applicationId))
        {
            return AjaxResult.success(reimbAttachmentMapper.selectByApplicationId(applicationId));
        }
        if (StringUtils.isNotEmpty(uploadToken))
        {
            return AjaxResult.success(reimbAttachmentMapper.selectByUploadToken(uploadToken));
        }
        return AjaxResult.success(new ArrayList<CyReimbAttachment>());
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

    private boolean isAttachmentEditable(CyReimbApplication application)
    {
        if (application == null)
        {
            return false;
        }
        return "draft".equals(application.getStatus())
                || "rejectedB".equals(application.getStatus())
                || "rejectedC".equals(application.getStatus())
                || "cancelled".equals(application.getStatus());
    }

    /**
     * 获取报销类型文本
     */
    private String getReimbTypeText(String reimbType)
    {
        if (StringUtils.isEmpty(reimbType))
        {
            return "";
        }

        // 根据字典值返回对应的文本（支持数字和字符串两种格式）
        switch (reimbType)
        {
            case "1":
            case "travel":
                return "差旅";
            case "2":
            case "entertainment":
                return "业务招待";
            case "3":
            case "office":
                return "办公费用";
            case "4":
            case "transport":
                return "交通补贴";
            case "5":
            case "other":
                return "其他";
            default:
                // 如果都不匹配，直接返回原始值
                return reimbType;
        }
    }

    /**
     * 根据开户行识别联行号
     */
    private String resolvePaySysBankCode(JSONObject bankInfo)
    {
        if (bankInfo == null || StringUtils.isEmpty(bankInfo.getString("bankName")))
        {
            return null;
        }

        CyBankBranchMatch match = bankBranchService.recognizePaySysBankCode(bankInfo.getString("bankName"));
        if (match == null || StringUtils.isEmpty(match.getPaySysBankCode()))
        {
            throw new IllegalArgumentException("未找到开户行信息，请检查开户行是否有误或更换其他银行卡");
        }
        return match.getPaySysBankCode();
    }

    /**
     * 选择票据页面
     */
    @GetMapping("/select-receipts")
    public String selectReceipts()
    {
        return "mobile/select-receipts";
    }

    /**
     * 获取企业启用的差旅类目列表
     */
    @GetMapping("/getTravelCategories")
    @ResponseBody
    public AjaxResult getTravelCategories(@RequestParam String companyId)
    {
        try
        {
            if (StringUtils.isEmpty(companyId))
            {
                return AjaxResult.error("企业ID不能为空");
            }

            // 查询企业启用的类目
            List<CyCompanyTravelCategory> categories = travelCategoryMapper.selectByCompanyId(companyId);

            // 转换为前端需要的格式
            Map<String, String> categoryLabelMap = getTravelCategoryLabelMap();
            List<Map<String, Object>> result = new ArrayList<>();
            for (CyCompanyTravelCategory category : categories)
            {
                Map<String, Object> item = new HashMap<>();
                item.put("categoryCode", category.getCategoryCode());
                item.put("categoryName", resolveTravelCategoryName(category, categoryLabelMap));
                item.put("configType", isTransportCategory(category.getCategoryCode()) ? "2" : category.getConfigType());  // 1补助 2限额
                item.put("amount", category.getAmount());  // 补助金额
                item.put("limitType", category.getLimitType());  // 1统一限额 2城市限额
                item.put("unifiedLimit", category.getUnifiedLimit());  // 统一限额
                item.put("receiptIndustries", category.getReceiptIndustries());  // 关联票据行业
                item.put("sortOrder", category.getSortOrder());
                item.put("noLimit", isTransportCategory(category.getCategoryCode()));
                result.add(item);
            }

            return AjaxResult.success(result);
        }
        catch (Exception e)
        {
            logger.error("获取差旅类目失败", e);
            return AjaxResult.error("获取失败：" + e.getMessage());
        }
    }

    /**
     * 获取员工所属企业的新建报销字段展示配置
     */
    @GetMapping("/getCreateFieldConfig")
    @ResponseBody
    public AjaxResult getCreateFieldConfig(@RequestParam String employeeId)
    {
        try
        {
            if (StringUtils.isEmpty(employeeId))
            {
                return AjaxResult.error("员工ID不能为空");
            }
            CyMemberInfoBasic memberInfo = memberInfoService.selectMemberByMemberId(employeeId);
            if (memberInfo == null)
            {
                return AjaxResult.error("未找到员工信息");
            }
            return AjaxResult.success(buildCreateFieldConfig(memberInfo.getBelongCompanyId()));
        }
        catch (Exception e)
        {
            logger.error("获取新建报销字段配置失败", e);
            return AjaxResult.error("获取失败：" + e.getMessage());
        }
    }

    /**
     * 根据票据自动生成行程信息
     */
    @PostMapping("/generateTripInfo")
    @ResponseBody
    public AjaxResult generateTripInfo(@RequestBody JSONObject jsonData)
    {
        try
        {
            String employeeId = jsonData.getString("employeeId");
            com.alibaba.fastjson.JSONArray receiptIds = jsonData.getJSONArray("receiptIds");
                
            if (StringUtils.isEmpty(employeeId) || receiptIds == null || receiptIds.isEmpty())
            {
                return AjaxResult.error("参数不完整");
            }
    
            List<Map<String, Object>> tripInfoList = new ArrayList<>();
    
            // 遍历票据ID，查询票据信息并生成行程信息
            for (int i = 0; i < receiptIds.size(); i++)
            {
                String receiptId = receiptIds.getString(i);
                CyReceiptInfo receipt = receiptInfoService.selectCyReceiptInfoById(receiptId);
                    
                if (isEmployeeReceipt(receipt) && "3".equals(receipt.getReceiptIndustry()))  // 交通行业
                {
                    Map<String, Object> tripInfo = new HashMap<>();
                    tripInfo.put("receiptId", receiptId);
                        
                    // 判断是火车还是飞机
                    if ("5".equals(receipt.getReceiptType()))
                    {
                        tripInfo.put("tripType", "1");  // 火车
                    }
                    else if ("6".equals(receipt.getReceiptType()))
                    {
                        tripInfo.put("tripType", "2");  // 飞机
                    }
                    else
                    {
                        tripInfo.put("tripType", "3");  // 其他
                    }
                        
                    // 从 OCR数据中提取行程信息
                    if (StringUtils.isNotEmpty(receipt.getOcrData()))
                    {
                        JSONObject ocrData = JSONObject.parseObject(receipt.getOcrData());
                        tripInfo.put("departureCity", ocrData.getString("leaveCity"));
                        tripInfo.put("destinationCity", ocrData.getString("arriveCity"));
                        tripInfo.put("trainFlightNumber", ocrData.getString("trainNumber"));
                        tripInfo.put("ticketPrice", receipt.getTotalAmount());
                            
                        // 注意：不使用开票日期作为出发时间，因为OCR识别的时间不精确（只有日期，没有小时）
                        // 让用户手动选择精确到小时的出发时间
                        // if (receipt.getInvoiceDate() != null)
                        // {
                        //     java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd");
                        //     tripInfo.put("departureTime", dateFormat.format(receipt.getInvoiceDate()));
                        // }
                    }
                        
                    tripInfoList.add(tripInfo);
                }
            }
    
            return AjaxResult.success(tripInfoList);
        }
        catch (Exception e)
        {
            logger.error("生成行程信息失败", e);
            return AjaxResult.error("生成失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取报销申请的行程信息列表
     */
    @GetMapping("/getTripInfoList")
    @ResponseBody
    public AjaxResult getTripInfoList(@RequestParam String applicationId)
    {
        try
        {
            if (StringUtils.isEmpty(applicationId))
            {
                return AjaxResult.error("申请ID不能为空");
            }
    
            List<CyReimbTripInfo> tripInfoList = tripInfoService.selectCyReimbTripInfoByApplicationId(applicationId);
                
            // 转换为前端需要的格式
            List<Map<String, Object>> result = new ArrayList<>();
            java.text.SimpleDateFormat timeFormat = new java.text.SimpleDateFormat("yyyy-MM-dd HH");
                
            for (CyReimbTripInfo tripInfo : tripInfoList)
            {
                Map<String, Object> item = new HashMap<>();
                item.put("id", tripInfo.getId());
                item.put("tripType", tripInfo.getTripType());
                item.put("departureCity", tripInfo.getDepartureCity());
                item.put("destinationCity", tripInfo.getDestinationCity());
                item.put("trainFlightNumber", tripInfo.getTrainFlightNumber());
                item.put("seatInfo", tripInfo.getSeatInfo());
                item.put("ticketPrice", tripInfo.getTicketPrice());
                item.put("receiptId", tripInfo.getReceiptId());
                    
                if (tripInfo.getDepartureTime() != null)
                {
                    item.put("departureTime", timeFormat.format(tripInfo.getDepartureTime()));
                }
                if (tripInfo.getArrivalTime() != null)
                {
                    item.put("arrivalTime", timeFormat.format(tripInfo.getArrivalTime()));
                }
                    
                result.add(item);
            }
    
            return AjaxResult.success(result);
        }
        catch (Exception e)
        {
            logger.error("获取行程信息失败", e);
            return AjaxResult.error("获取失败：" + e.getMessage());
        }
    }

    /**
     * 获取员工待报销的票据列表
     */
    @GetMapping("/getPendingReceipts")
    @ResponseBody
    public AjaxResult getPendingReceipts(@RequestParam String employeeId, @RequestParam(required = false) String categoryCode)
    {
        try
        {
            if (StringUtils.isEmpty(employeeId))
            {
                return AjaxResult.error("员工ID不能为空");
            }

            // 查询待报销的票据（use_status = '0'）
            CyReceiptInfo queryParam = new CyReceiptInfo();
            queryParam.setEmployeeId(employeeId);
            queryParam.setDataSource(CyReceiptInfo.DATA_SOURCE_EMPLOYEE);
            queryParam.setUseStatus("0");  // 待使用
            queryParam.setStatus("0");     // 正常状态

            List<CyReceiptInfo> receiptList = receiptInfoService.selectCyReceiptInfoList(queryParam);
            receiptList = receiptList.stream()
                    .filter(receipt -> !"2".equals(receipt.getVerifyStatus()))
                    .collect(java.util.stream.Collectors.toList());

            // 如果传入了类目编码，根据类目的票据行业进行筛选
            if (StringUtils.isNotEmpty(categoryCode))
            {
                // 查询类目配置，获取关联的票据行业
                CyCompanyTravelCategory categoryQuery = new CyCompanyTravelCategory();
                categoryQuery.setCategoryCode(categoryCode);
                List<CyCompanyTravelCategory> categories = travelCategoryMapper.selectCyCompanyTravelCategoryList(categoryQuery);

                if (categories != null && !categories.isEmpty())
                {
                    String receiptIndustries = categories.get(0).getReceiptIndustries();
                    if (StringUtils.isNotEmpty(receiptIndustries))
                    {
                        // 解析票据行业列表（逗号分隔）
                        String[] industries = receiptIndustries.split(",");
                        List<String> industryList = new ArrayList<>();
                        for (String industry : industries) {
                            industryList.add(industry.trim());
                        }

                        // 筛选票据：只保留匹配行业的票据
                        receiptList = receiptList.stream()
                                .filter(receipt -> {
                                    String receiptIndustry = receipt.getReceiptIndustry();
                                    // 如果票据没有设置行业，默认为"2"（其他）
                                    if (StringUtils.isEmpty(receiptIndustry)) {
                                        receiptIndustry = "2";
                                    }
                                    return industryList.contains(receiptIndustry);
                                })
                                .collect(java.util.stream.Collectors.toList());
                    }
                }
            }

            return AjaxResult.success(receiptList);
        }
        catch (Exception e)
        {
            logger.error("获取待报销票据失败", e);
            return AjaxResult.error("获取失败：" + e.getMessage());
        }
    }

    /**
     * 根据票据ID列表获取票据详情
     */
    @GetMapping("/getReceiptDetails")
    @ResponseBody
    public AjaxResult getReceiptDetails(@RequestParam String ids)
    {
        try
        {
            if (StringUtils.isEmpty(ids))
            {
                return AjaxResult.error("票据ID不能为空");
            }

            // 解析票据ID列表
            String[] idArray = ids.split(",");
            List<Map<String, Object>> receiptList = new ArrayList<>();

            for (String id : idArray)
            {
                CyReceiptInfo receipt = receiptInfoService.selectCyReceiptInfoById(id);
                if (isEmployeeReceipt(receipt))
                {
                    Map<String, Object> receiptMap = new HashMap<>();
                    receiptMap.put("id", receipt.getId());
                    receiptMap.put("receiptType", receipt.getReceiptType());
                    receiptMap.put("totalAmount", receipt.getTotalAmount());
                    receiptMap.put("amount", receipt.getAmount());
                    receiptMap.put("invoiceNumber", receipt.getInvoiceNumber());
                    receiptList.add(receiptMap);
                }
            }

            return AjaxResult.success(receiptList);
        }
        catch (Exception e)
        {
            logger.error("获取票据详情失败", e);
            return AjaxResult.error("获取失败：" + e.getMessage());
        }
    }

    /**
     * 计算规则校验结果
     */
    @PostMapping("/calculateValidation")
    @ResponseBody
    public AjaxResult calculateValidation(@RequestBody JSONObject jsonData)
    {
        try
        {
            String companyId = jsonData.getString("companyId");
            String startDate = jsonData.getString("startDate");
            String endDate = jsonData.getString("endDate");

            if (StringUtils.isEmpty(companyId))
            {
                return AjaxResult.error("企业ID不能为空");
            }

            if (StringUtils.isEmpty(startDate) || StringUtils.isEmpty(endDate))
            {
                return AjaxResult.error("请选择出差时间");
            }

            return AjaxResult.success(buildValidationResult(companyId, jsonData));
        }
        catch (Exception e)
        {
            logger.error("计算规则校验失败", e);
            return AjaxResult.error("计算失败：" + e.getMessage());
        }
    }

    /**
     * 检查票据验真状态
     */
    @PostMapping("/checkReceiptVerifyStatus")
    @ResponseBody
    public AjaxResult checkReceiptVerifyStatus(@RequestBody JSONObject jsonData)
    {
        try
        {
            com.alibaba.fastjson.JSONArray receiptIdsArray = jsonData.getJSONArray("receiptIds");
            if (receiptIdsArray == null || receiptIdsArray.isEmpty())
            {
                Map<String, Object> result = new HashMap<>();
                result.put("hasUnverified", false);
                return AjaxResult.success(result);
            }

            // 检查每个票据的验真状态
            boolean hasUnverified = false;
            for (int i = 0; i < receiptIdsArray.size(); i++)
            {
                String receiptId = receiptIdsArray.getString(i);
                CyReceiptInfo receipt = receiptInfoService.selectCyReceiptInfoById(receiptId);

                if (isEmployeeReceipt(receipt))
                {
                    // 已验真和收到纸质票视同验真
                    if (!isReceiptVerified(receipt.getVerifyStatus()))
                    {
                        hasUnverified = true;
                        break;
                    }
                }
            }

            Map<String, Object> result = new HashMap<>();
            result.put("hasUnverified", hasUnverified);

            return AjaxResult.success(result);
        }
        catch (Exception e)
        {
            logger.error("检查票据验真状态失败", e);
            return AjaxResult.error("检查失败：" + e.getMessage());
        }
    }

    /**
     * 根据城市代码获取限额
     */
    private BigDecimal getCityLimit(String categoryId, String cityCode)
    {
        try
        {
            if (StringUtils.isEmpty(cityCode))
            {
                return BigDecimal.ZERO;
            }

            // 查询该类目的所有城市限额配置
            List<CyCompanyPolicyCityLimit> cityLimits = cityLimitMapper.selectByCategoryId(categoryId);

            if (cityLimits == null || cityLimits.isEmpty())
            {
                return BigDecimal.ZERO;
            }

            // 遍历城市限额，查找匹配的城市
            for (CyCompanyPolicyCityLimit limit : cityLimits)
            {
                // 查询该城市类型关联的城市
                List<CyCompanyPolicyCityRel> cityRels = cityRelMapper.selectByCityLimitId(limit.getId());

                for (CyCompanyPolicyCityRel rel : cityRels)
                {
                    if (cityCode.equalsIgnoreCase(rel.getCityCode())
                            || cityCode.equals(rel.getCityName()))
                    {
                        // 找到匹配的城市，返回限额
                        return limit.getLimitAmount() != null ? limit.getLimitAmount() : BigDecimal.ZERO;
                    }
                }
            }

            // 如果没有找到匹配的城市，返回“其他城市”的限额
            for (CyCompanyPolicyCityLimit limit : cityLimits)
            {
                if ("other".equals(limit.getCityTypeCode()))
                {
                    return limit.getLimitAmount() != null ? limit.getLimitAmount() : BigDecimal.ZERO;
                }
            }

            return BigDecimal.ZERO;
        }
        catch (Exception e)
        {
            logger.error("获取城市限额失败", e);
            return BigDecimal.ZERO;
        }
    }

    /**
     * 创建报销申请
     */
    @PostMapping("/create")
    @ResponseBody
    public AjaxResult createReimbApplication(@RequestBody JSONObject jsonData)
    {
        try
        {
            // 获取员工信息，确定企业ID
            String employeeId = jsonData.getString("employeeId");
            if (StringUtils.isEmpty(employeeId))
            {
                return AjaxResult.error("员工ID不能为空");
            }

            CyMemberInfoBasic memberInfo = memberInfoService.selectMemberByMemberId(employeeId);
            if (memberInfo == null)
            {
                return AjaxResult.error("未找到员工信息");
            }

            String companyId = memberInfo.getBelongCompanyId();
            String employeeName = memberInfo.getName();  // 获取员工姓名
            ClientCompanyConfig createFieldConfig = companyConfigMapper.selectByCompanyId(companyId);

            // 查询企业信息
            String companyName = "";
            if (StringUtils.isNotEmpty(companyId))
            {
                CyCompanyInfoBasic companyInfo = companyInfoService.selectCompanyById(companyId);
                if (companyInfo != null)
                {
                    companyName = companyInfo.getCompanyName();
                }
            }

            // 生成报销标题：员工名称+报销类型+日期
            String reimbType = jsonData.getString("reimbType");
            String reimbTypeText = getReimbTypeText(reimbType);
            // 如果报销类型文本为空，使用原始值
            if (StringUtils.isEmpty(reimbTypeText)) {
                reimbTypeText = reimbType != null ? reimbType : "";
            }
            String startDate = jsonData.getString("startDate");
            String title = employeeName + reimbTypeText + "报销（" + startDate + "）";

            logger.info("生成报销标题 - 员工:{}, 类型:{}, 类型文本:{}, 日期:{}, 标题:{}",
                    employeeName, reimbType, reimbTypeText, startDate, title);

            // 生成申请单号：CYSTAFFBXD + 年月日 + 8位序号（当天数量+1）
            java.text.SimpleDateFormat dateFmt = new java.text.SimpleDateFormat("yyyyMMdd");
            String dateStr = dateFmt.format(new java.util.Date());
            
            // 查询今日已创建的报销单数量，然后+1
            int todayCount = reimbApplicationMapper.countTodayApplications(dateStr);
            int sequenceNumber = todayCount + 1;
            
            // 格式化为8位数字，前面补零
            String sequenceStr = String.format("%08d", sequenceNumber);
            String applicationNo = "CYSTAFFBXD" + dateStr + sequenceStr;

            // 创建报销申请对象
            CyReimbApplication application = new CyReimbApplication();
            application.setId(IdUtils.fastSimpleUUID());
            application.setApplicationNo(applicationNo);
            application.setCompanyId(companyId);
            application.setCompanyName(companyName);  // 设置企业名称
            application.setEmployeeId(employeeId);
            application.setEmployeeName(employeeName);  // 设置员工姓名
            application.setTitle(title);  // 设置报销标题
            application.setReimbType(jsonData.getString("reimbType"));
            application.setDepartureCity(jsonData.getString("departureCity"));
            application.setDestinationCity(jsonData.getString("destinationCity"));

            // 解析日期
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
            application.setStartDate(sdf.parse(jsonData.getString("startDate")));
            application.setEndDate(sdf.parse(jsonData.getString("endDate")));

            // 计算出差天数
            long diffInMillis = application.getEndDate().getTime() - application.getStartDate().getTime();
            int days = (int) (diffInMillis / (1000 * 60 * 60 * 24)) + 1;
            application.setDays(days);

            application.setReason(jsonData.getString("reason"));
            if (isCreateFieldEnabled(createFieldConfig, "projectName"))
            {
                application.setProjectName(jsonData.getString("projectName"));
            }
            if (isCreateFieldEnabled(createFieldConfig, "projectCode"))
            {
                application.setProjectCode(jsonData.getString("projectCode"));
            }
            if (isCreateFieldEnabled(createFieldConfig, "loanAmount"))
            {
                application.setLoanAmount(jsonData.getBigDecimal("loanAmount") != null ? jsonData.getBigDecimal("loanAmount") : BigDecimal.ZERO);
            }
            JSONObject bankInfo = jsonData.getJSONObject("bankInfo");
            if (bankInfo != null)
            {
                application.setBankAccountName(bankInfo.getString("accountName"));
                application.setBankName(bankInfo.getString("bankName"));
                application.setPaySysBankCode(resolvePaySysBankCode(bankInfo));
                application.setBankCardNo(bankInfo.getString("bankCardNo"));
            }

            // 金额信息。交通费固定为票据金额，后端按类目重新计算，避免前端篡改。
            BigDecimal reimburseAmount = calculateSubmittedReimburseAmount(companyId, jsonData);
            BigDecimal subsidyAmount = jsonData.getBigDecimal("subsidyAmount") != null ?
                    jsonData.getBigDecimal("subsidyAmount") : BigDecimal.ZERO;

            if (BigDecimal.ZERO.compareTo(subsidyAmount) == 0)
            {
                subsidyAmount = calculateSubmittedCategoryAmount(companyId, jsonData, "1");
            }

            application.setReimburseAmount(reimburseAmount);
            application.setSubsidyAmount(subsidyAmount);
            application.setTotalAmount(reimburseAmount.add(subsidyAmount));

            BigDecimal receiptTotalAmount = calculateSubmittedReceiptTotal(companyId, jsonData);
            application.setReceiptTotalAmount(receiptTotalAmount);

            // 执行规则校验，获取校验结果
            JSONObject validationData = performValidation(companyId, jsonData);

            // 设置校验结果
            application.setValidationStatus(validationData.getString("overallStatus"));
            application.setReimburseValidationStatus(validationData.getString("reimburseStatus"));
            application.setSubsidyValidationStatus(validationData.getString("subsidyStatus"));
            application.setMaxReimburseAmount(validationData.getBigDecimal("maxReimburseAmount"));
            application.setMaxSubsidyAmount(validationData.getBigDecimal("maxSubsidyAmount"));
            application.setValidationDetail(validationData.toJSONString());

            // 检查票据验真状态
            JSONObject receiptCheckData = checkReceiptVerifyStatusInternal(jsonData);
            application.setHasUnverifiedReceipt(receiptCheckData.getBooleanValue("hasUnverified") ? 1 : 0);
            application.setNeedMailReceipt(receiptCheckData.getBooleanValue("hasUnverified") ? 1 : 0);
            application.setUnverifiedReceiptIds(receiptCheckData.getString("unverifiedReceiptIds"));

            // 设置初始状态为已提交
            application.setStatus("submitted");
            application.setDataSource("员工");
            application.setSubmitTime(new java.util.Date());
            application.setCreateBy(employeeId);

            // 保存报销申请
            reimbApplicationMapper.insertCyReimbApplication(application);

            // 保存类目明细
            saveCategoryDetails(application.getId(), jsonData);
            
            // 保存行程信息
            saveTripInfo(application.getId(), jsonData, employeeId);
            // 保存住宿信息
            saveLodgingInfo(application.getId(), jsonData, employeeId);
            
            // 更新票据使用状态为"报销中"
            updateReceiptUseStatus(jsonData, "1");

            String attachmentToken = jsonData.getString("attachmentToken");
            if (StringUtils.isNotEmpty(attachmentToken))
            {
                reimbAttachmentMapper.bindUploadToken(attachmentToken, application.getId(), companyId, employeeId);
            }

            // 记录流程日志：员工提交
            processLogService.recordProcessLog(
                    application.getId(),
                    applicationNo,
                    "submit",  // 流程类型：提交
                    null,  // from_status: 无（从草稿到已提交）
                    "submitted",  // to_status: 已提交
                    employeeId,  // operator_id
                    employeeName,  // operator_name
                    "employee",  // operator_role: 员工
                    "员工提交报销申请"  // remark
            );

            Map<String, Object> result = new HashMap<>();
            result.put("applicationId", application.getId());
            result.put("applicationNo", applicationNo);

            return AjaxResult.success(result);
        }
        catch (Exception e)
        {
            logger.error("创建报销申请失败", e);
            return AjaxResult.error("创建失败：" + e.getMessage());
        }
    }

    /**
     * 执行规则校验
     */
    private JSONObject performValidation(String companyId, JSONObject jsonData)
    {
        try
        {
            return buildValidationResult(companyId, jsonData);
        }
        catch (Exception e)
        {
            logger.error("执行规则校验失败", e);
            JSONObject result = new JSONObject();
            result.put("overallStatus", "normal");
            result.put("reimburseStatus", "normal");
            result.put("subsidyStatus", "normal");
            result.put("maxReimburseAmount", BigDecimal.ZERO);
            result.put("maxSubsidyAmount", BigDecimal.ZERO);
            result.put("totalReimburseAmount", BigDecimal.ZERO);
            result.put("totalSubsidyAmount", BigDecimal.ZERO);
            result.put("days", 0);
            result.put("categoryDetails", new ArrayList<>());
            return result;
        }
    }

    private JSONObject buildValidationResult(String companyId, JSONObject jsonData) throws Exception
    {
        String startDate = jsonData.getString("startDate");
        String endDate = jsonData.getString("endDate");
        JSONObject categoriesData = jsonData.getJSONObject("categoriesData");
        com.alibaba.fastjson.JSONArray tripInfoList = jsonData.getJSONArray("tripInfoList");
        com.alibaba.fastjson.JSONArray lodgingInfoList = jsonData.getJSONArray("lodgingInfoList");

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
        java.util.Date start = sdf.parse(startDate);
        java.util.Date end = sdf.parse(endDate);
        long diffInMillis = end.getTime() - start.getTime();
        int days = (int) (diffInMillis / (1000 * 60 * 60 * 24)) + 1;
        if (days <= 0)
        {
            throw new IllegalArgumentException("结束日期必须大于或等于开始日期");
        }

        int lodgingDays = calculateLodgingDays(lodgingInfoList);
        if (lodgingDays > days)
        {
            lodgingDays = days;
        }

        List<CyCompanyTravelCategory> categories = travelCategoryMapper.selectByCompanyId(companyId);
        BigDecimal totalReimburseAmount = BigDecimal.ZERO;
        BigDecimal totalSubsidyAmount = BigDecimal.ZERO;
        BigDecimal maxReimburseAmount = BigDecimal.ZERO;
        BigDecimal maxSubsidyAmount = BigDecimal.ZERO;
        List<Map<String, Object>> categoryDetails = new ArrayList<>();
        Map<String, String> categoryLabelMap = getTravelCategoryLabelMap();

        for (CyCompanyTravelCategory category : categories)
        {
            JSONObject categoryData = categoriesData != null ? categoriesData.getJSONObject(category.getCategoryCode()) : null;
            Map<String, Object> categoryDetail = new HashMap<>();
            categoryDetail.put("categoryCode", category.getCategoryCode());
            categoryDetail.put("categoryName", resolveTravelCategoryName(category, categoryLabelMap));
            categoryDetail.put("configType", isTransportCategory(category.getCategoryCode()) ? "2" : category.getConfigType());

            if (isLimitCategory(category))
            {
                BigDecimal receiptAmount = calculateReceiptAmount(category.getCategoryCode(), categoryData, tripInfoList, lodgingInfoList);
                BigDecimal userAmount = resolveSubmittedLimitAmount(category, categoryData, receiptAmount);
                categoryDetail.put("userAmount", userAmount);
                totalReimburseAmount = totalReimburseAmount.add(userAmount);

                BigDecimal policyMaxAmount;
                BigDecimal categoryMaxReimburse;
                if (isTransportCategory(category.getCategoryCode()))
                {
                    policyMaxAmount = receiptAmount;
                    categoryMaxReimburse = receiptAmount;
                    categoryDetail.put("days", 0);
                    categoryDetail.put("limitPerDay", BigDecimal.ZERO);
                    categoryDetail.put("noLimit", true);
                }
                else if ("accommodation".equals(category.getCategoryCode()))
                {
                    policyMaxAmount = calculateAccommodationPolicyMax(category, lodgingInfoList, days);
                    categoryMaxReimburse = policyMaxAmount.min(receiptAmount);
                    categoryDetail.put("days", lodgingDays);
                }
                else
                {
                    int categoryDays = getCategoryDays(category.getCategoryCode(), days, lodgingDays);
                    BigDecimal limitPerDay = resolveLimitPerDay(category, jsonData, tripInfoList);
                    policyMaxAmount = limitPerDay.multiply(new BigDecimal(categoryDays));
                    categoryMaxReimburse = policyMaxAmount.min(receiptAmount);
                    categoryDetail.put("days", categoryDays);
                    categoryDetail.put("limitPerDay", limitPerDay);
                }

                maxReimburseAmount = maxReimburseAmount.add(categoryMaxReimburse);

                categoryDetail.put("policyMaxAmount", policyMaxAmount);
                categoryDetail.put("receiptAmount", receiptAmount);
                categoryDetail.put("maxAmount", categoryMaxReimburse);
            }
            else if ("1".equals(category.getConfigType()))
            {
                BigDecimal userAmount = categoryData != null && categoryData.getBigDecimal("manualAmount") != null
                        ? categoryData.getBigDecimal("manualAmount") : BigDecimal.ZERO;
                categoryDetail.put("userAmount", userAmount);

                int categoryDays = getCategoryDays(category.getCategoryCode(), days, lodgingDays);
                BigDecimal subsidyPerDay = category.getAmount() != null ? category.getAmount() : BigDecimal.ZERO;
                BigDecimal categoryMaxSubsidy = subsidyPerDay.multiply(new BigDecimal(categoryDays));
                totalSubsidyAmount = totalSubsidyAmount.add(userAmount);
                maxSubsidyAmount = maxSubsidyAmount.add(categoryMaxSubsidy);

                categoryDetail.put("days", categoryDays);
                categoryDetail.put("subsidyPerDay", subsidyPerDay);
                categoryDetail.put("maxAmount", categoryMaxSubsidy);
            }

            categoryDetails.add(categoryDetail);
        }

        String reimburseStatus = totalReimburseAmount.compareTo(maxReimburseAmount) > 0 ? "over" : "normal";
        String subsidyStatus = totalSubsidyAmount.compareTo(maxSubsidyAmount) > 0 ? "over" : "normal";
        String overallStatus = ("over".equals(reimburseStatus) || "over".equals(subsidyStatus)) ? "over" : "normal";
        BigDecimal totalReceiptAmount = sumReceiptAmountFromEntries(tripInfoList)
                .add(sumReceiptAmountFromEntries(lodgingInfoList))
                .add(sumCategoryReceiptAmount(categoriesData, categories));
        boolean receiptAmountMismatch = totalReceiptAmount.compareTo(totalReimburseAmount) != 0;

        JSONObject result = new JSONObject();
        result.put("days", days);
        result.put("lodgingDays", lodgingDays);
        result.put("totalReimburseAmount", totalReimburseAmount);
        result.put("totalSubsidyAmount", totalSubsidyAmount);
        result.put("totalReceiptAmount", totalReceiptAmount);
        result.put("maxReimburseAmount", maxReimburseAmount);
        result.put("maxSubsidyAmount", maxSubsidyAmount);
        result.put("reimburseStatus", reimburseStatus);
        result.put("subsidyStatus", subsidyStatus);
        result.put("overallStatus", overallStatus);
        result.put("receiptAmountMismatch", receiptAmountMismatch);
        result.put("receiptAmountMismatchMessage", receiptAmountMismatch ? "票据金额与实际报销额不一致" : "");
        result.put("categoryDetails", categoryDetails);
        return result;
    }

    private int getCategoryDays(String categoryCode, int totalDays, int lodgingDays)
    {
        if ("accommodation".equals(categoryCode))
        {
            return lodgingDays;
        }
        return totalDays;
    }

    private int calculateLodgingDays(com.alibaba.fastjson.JSONArray lodgingInfoList) throws Exception
    {
        if (lodgingInfoList == null || lodgingInfoList.isEmpty())
        {
            return 0;
        }

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
        int totalDays = 0;
        for (int i = 0; i < lodgingInfoList.size(); i++)
        {
            JSONObject lodging = lodgingInfoList.getJSONObject(i);
            String checkInDate = lodging.getString("checkInDate");
            String checkOutDate = lodging.getString("checkOutDate");
            if (StringUtils.isEmpty(checkInDate) || StringUtils.isEmpty(checkOutDate))
            {
                continue;
            }

            java.util.Date start = sdf.parse(checkInDate);
            java.util.Date end = sdf.parse(checkOutDate);
            long diffInMillis = end.getTime() - start.getTime();
            int days = (int) (diffInMillis / (1000 * 60 * 60 * 24));
            if (days > 0)
            {
                totalDays += days;
            }
        }
        return totalDays;
    }

    private BigDecimal resolveLimitPerDay(CyCompanyTravelCategory category, JSONObject jsonData, com.alibaba.fastjson.JSONArray tripInfoList)
    {
        if ("1".equals(category.getLimitType()))
        {
            return category.getUnifiedLimit() != null ? category.getUnifiedLimit() : BigDecimal.ZERO;
        }

        String destinationCity = jsonData.getString("destinationCity");
        if ((StringUtils.isEmpty(destinationCity)) && tripInfoList != null && !tripInfoList.isEmpty())
        {
            JSONObject lastTrip = tripInfoList.getJSONObject(tripInfoList.size() - 1);
            destinationCity = lastTrip.getString("destinationCity");
        }
        return StringUtils.isNotEmpty(destinationCity) ? getCityLimit(category.getId(), destinationCity) : BigDecimal.ZERO;
    }

    private BigDecimal calculateAccommodationPolicyMax(CyCompanyTravelCategory category, com.alibaba.fastjson.JSONArray lodgingInfoList, int totalDays) throws Exception
    {
        if (lodgingInfoList == null || lodgingInfoList.isEmpty())
        {
            return BigDecimal.ZERO;
        }

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
        BigDecimal totalPolicyMax = BigDecimal.ZERO;
        int countedDays = 0;

        for (int i = 0; i < lodgingInfoList.size(); i++)
        {
            JSONObject lodging = lodgingInfoList.getJSONObject(i);
            String checkInDate = lodging.getString("checkInDate");
            String checkOutDate = lodging.getString("checkOutDate");
            if (StringUtils.isEmpty(checkInDate) || StringUtils.isEmpty(checkOutDate))
            {
                continue;
            }

            java.util.Date start = sdf.parse(checkInDate);
            java.util.Date end = sdf.parse(checkOutDate);
            long diffInMillis = end.getTime() - start.getTime();
            int days = (int) (diffInMillis / (1000 * 60 * 60 * 24));
            if (days <= 0)
            {
                continue;
            }

            int availableDays = Math.min(days, Math.max(totalDays - countedDays, 0));
            countedDays += availableDays;
            if (availableDays <= 0)
            {
                continue;
            }

            BigDecimal limitPerDay;
            if ("1".equals(category.getLimitType()))
            {
                limitPerDay = category.getUnifiedLimit() != null ? category.getUnifiedLimit() : BigDecimal.ZERO;
            }
            else
            {
                String cityCode = lodging.getString("locationCode");
                if (StringUtils.isEmpty(cityCode))
                {
                    cityCode = lodging.getString("location");
                }
                limitPerDay = getCityLimit(category.getId(), cityCode);
            }

            totalPolicyMax = totalPolicyMax.add(limitPerDay.multiply(new BigDecimal(availableDays)));
        }

        return totalPolicyMax;
    }

    private BigDecimal resolveAccommodationDisplayLimitPerDay(CyCompanyTravelCategory category, com.alibaba.fastjson.JSONArray lodgingInfoList)
    {
        if ("1".equals(category.getLimitType()))
        {
            return category.getUnifiedLimit() != null ? category.getUnifiedLimit() : BigDecimal.ZERO;
        }

        if (lodgingInfoList == null || lodgingInfoList.isEmpty())
        {
            return BigDecimal.ZERO;
        }

        JSONObject lodging = lodgingInfoList.getJSONObject(0);
        String cityCode = lodging.getString("locationCode");
        if (StringUtils.isEmpty(cityCode))
        {
            cityCode = lodging.getString("location");
        }
        return StringUtils.isNotEmpty(cityCode) ? getCityLimit(category.getId(), cityCode) : BigDecimal.ZERO;
    }

    private BigDecimal calculateReceiptAmount(String categoryCode, JSONObject categoryData,
                                              com.alibaba.fastjson.JSONArray tripInfoList,
                                              com.alibaba.fastjson.JSONArray lodgingInfoList)
    {
        if ("transport".equals(categoryCode))
        {
            BigDecimal entryAmount = sumReceiptAmountFromEntries(tripInfoList);
            return BigDecimal.ZERO.compareTo(entryAmount) == 0 && categoryData != null && categoryData.getBigDecimal("totalAmount") != null
                    ? categoryData.getBigDecimal("totalAmount") : entryAmount;
        }

        if ("accommodation".equals(categoryCode))
        {
            BigDecimal entryAmount = sumReceiptAmountFromEntries(lodgingInfoList);
            return BigDecimal.ZERO.compareTo(entryAmount) == 0 && categoryData != null && categoryData.getBigDecimal("totalAmount") != null
                    ? categoryData.getBigDecimal("totalAmount") : entryAmount;
        }

        return categoryData != null && categoryData.getBigDecimal("totalAmount") != null
                ? categoryData.getBigDecimal("totalAmount") : BigDecimal.ZERO;
    }

    private boolean isTransportCategory(String categoryCode)
    {
        return "transport".equals(categoryCode);
    }

    private boolean isLimitCategory(CyCompanyTravelCategory category)
    {
        return category != null && ("2".equals(category.getConfigType()) || isTransportCategory(category.getCategoryCode()));
    }

    private BigDecimal resolveSubmittedLimitAmount(CyCompanyTravelCategory category, JSONObject categoryData, BigDecimal receiptAmount)
    {
        if (isTransportCategory(category.getCategoryCode()))
        {
            return receiptAmount != null ? receiptAmount : BigDecimal.ZERO;
        }

        if (categoryData != null && categoryData.getBigDecimal("manualAmount") != null)
        {
            return categoryData.getBigDecimal("manualAmount");
        }

        return receiptAmount != null ? receiptAmount : BigDecimal.ZERO;
    }

    private BigDecimal calculateSubmittedReimburseAmount(String companyId, JSONObject jsonData)
    {
        if (StringUtils.isEmpty(companyId))
        {
            return BigDecimal.ZERO;
        }

        List<CyCompanyTravelCategory> categories = travelCategoryMapper.selectByCompanyId(companyId);
        if (categories == null || categories.isEmpty())
        {
            return jsonData.getBigDecimal("reimburseAmount") != null ? jsonData.getBigDecimal("reimburseAmount") : BigDecimal.ZERO;
        }

        JSONObject categoriesData = jsonData.getJSONObject("categoriesData");
        com.alibaba.fastjson.JSONArray tripInfoList = jsonData.getJSONArray("tripInfoList");
        com.alibaba.fastjson.JSONArray lodgingInfoList = jsonData.getJSONArray("lodgingInfoList");

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CyCompanyTravelCategory category : categories)
        {
            if (!isLimitCategory(category))
            {
                continue;
            }

            JSONObject categoryData = categoriesData != null ? categoriesData.getJSONObject(category.getCategoryCode()) : null;
            BigDecimal receiptAmount = calculateReceiptAmount(category.getCategoryCode(), categoryData, tripInfoList, lodgingInfoList);
            totalAmount = totalAmount.add(resolveSubmittedLimitAmount(category, categoryData, receiptAmount));
        }

        return totalAmount;
    }

    private BigDecimal calculateSubmittedReceiptTotal(String companyId, JSONObject jsonData)
    {
        if (StringUtils.isEmpty(companyId))
        {
            return BigDecimal.ZERO;
        }

        List<CyCompanyTravelCategory> categories = travelCategoryMapper.selectByCompanyId(companyId);
        if (categories == null || categories.isEmpty())
        {
            return BigDecimal.ZERO;
        }

        JSONObject categoriesData = jsonData.getJSONObject("categoriesData");
        com.alibaba.fastjson.JSONArray tripInfoList = jsonData.getJSONArray("tripInfoList");
        com.alibaba.fastjson.JSONArray lodgingInfoList = jsonData.getJSONArray("lodgingInfoList");

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CyCompanyTravelCategory category : categories)
        {
            if (!isLimitCategory(category))
            {
                continue;
            }

            JSONObject categoryData = categoriesData != null ? categoriesData.getJSONObject(category.getCategoryCode()) : null;
            totalAmount = totalAmount.add(calculateReceiptAmount(category.getCategoryCode(), categoryData, tripInfoList, lodgingInfoList));
        }

        return totalAmount;
    }

    private BigDecimal sumReceiptAmountFromEntries(com.alibaba.fastjson.JSONArray entryList)
    {
        if (entryList == null || entryList.isEmpty())
        {
            return BigDecimal.ZERO;
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (int i = 0; i < entryList.size(); i++)
        {
            JSONObject entry = entryList.getJSONObject(i);
            com.alibaba.fastjson.JSONArray receipts = entry.getJSONArray("receipts");
            if (receipts == null)
            {
                continue;
            }

            for (int j = 0; j < receipts.size(); j++)
            {
                JSONObject receipt = receipts.getJSONObject(j);
                if (receipt == null)
                {
                    continue;
                }

                BigDecimal amount = receipt.getBigDecimal("totalAmount");
                if (amount == null)
                {
                    amount = receipt.getBigDecimal("amount");
                }
                if (amount != null)
                {
                    totalAmount = totalAmount.add(amount);
                }
            }
        }

        return totalAmount;
    }

    private java.util.List<String> collectReceiptIdsFromEntries(com.alibaba.fastjson.JSONArray entryList)
    {
        java.util.LinkedHashSet<String> receiptIds = new java.util.LinkedHashSet<>();
        if (entryList == null || entryList.isEmpty())
        {
            return new java.util.ArrayList<>();
        }

        for (int i = 0; i < entryList.size(); i++)
        {
            JSONObject entry = entryList.getJSONObject(i);
            com.alibaba.fastjson.JSONArray receipts = entry.getJSONArray("receipts");
            if (receipts == null)
            {
                continue;
            }

            for (int j = 0; j < receipts.size(); j++)
            {
                JSONObject receipt = receipts.getJSONObject(j);
                if (receipt != null && StringUtils.isNotEmpty(receipt.getString("id")))
                {
                    receiptIds.add(receipt.getString("id"));
                }
            }
        }

        return new java.util.ArrayList<>(receiptIds);
    }

    private java.util.List<String> collectReceiptIdsFromCategoryData(JSONObject categoryData)
    {
        java.util.LinkedHashSet<String> receiptIds = new java.util.LinkedHashSet<>();
        if (categoryData == null)
        {
            return new java.util.ArrayList<>();
        }

        com.alibaba.fastjson.JSONArray receipts = categoryData.getJSONArray("receipts");
        if (receipts != null)
        {
            for (int i = 0; i < receipts.size(); i++)
            {
                String receiptId = receipts.getString(i);
                if (StringUtils.isNotEmpty(receiptId))
                {
                    receiptIds.add(receiptId);
                }
            }
        }

        return new java.util.ArrayList<>(receiptIds);
    }

    private BigDecimal sumCategoryReceiptAmount(JSONObject categoriesData, List<CyCompanyTravelCategory> categories)
    {
        if (categoriesData == null || categories == null || categories.isEmpty())
        {
            return BigDecimal.ZERO;
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CyCompanyTravelCategory category : categories)
        {
            if ("transport".equals(category.getCategoryCode()) || "accommodation".equals(category.getCategoryCode()))
            {
                continue;
            }

            JSONObject categoryData = categoriesData.getJSONObject(category.getCategoryCode());
            if (categoryData != null && categoryData.getBigDecimal("totalAmount") != null)
            {
                totalAmount = totalAmount.add(categoryData.getBigDecimal("totalAmount"));
            }
        }
        return totalAmount;
    }

    private BigDecimal calculateSubmittedCategoryAmount(String companyId, JSONObject jsonData, String configType)
    {
        if (StringUtils.isEmpty(companyId))
        {
            return BigDecimal.ZERO;
        }

        JSONObject categoriesData = jsonData.getJSONObject("categoriesData");
        if (categoriesData == null)
        {
            return BigDecimal.ZERO;
        }

        List<CyCompanyTravelCategory> categories = travelCategoryMapper.selectByCompanyId(companyId);
        if (categories == null || categories.isEmpty())
        {
            return BigDecimal.ZERO;
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CyCompanyTravelCategory category : categories)
        {
            if ("2".equals(configType) && !isLimitCategory(category))
            {
                continue;
            }
            if (!"2".equals(configType) && isTransportCategory(category.getCategoryCode()))
            {
                continue;
            }
            if (!"2".equals(configType) && !configType.equals(category.getConfigType()))
            {
                continue;
            }

            if ("2".equals(configType))
            {
                JSONObject categoryData = categoriesData.getJSONObject(category.getCategoryCode());
                BigDecimal receiptAmount = calculateReceiptAmount(category.getCategoryCode(), categoryData,
                        jsonData.getJSONArray("tripInfoList"), jsonData.getJSONArray("lodgingInfoList"));
                totalAmount = totalAmount.add(resolveSubmittedLimitAmount(category, categoryData, receiptAmount));
                continue;
            }

            JSONObject categoryData = categoriesData.getJSONObject(category.getCategoryCode());
            if (categoryData == null)
            {
                continue;
            }

            BigDecimal manualAmount = categoryData.getBigDecimal("manualAmount");
            if (manualAmount != null)
            {
                totalAmount = totalAmount.add(manualAmount);
            }
        }

        return totalAmount;
    }

    /**
     * 内部检查票据验真状态
     */
    private JSONObject checkReceiptVerifyStatusInternal(JSONObject jsonData)
    {
        JSONObject result = new JSONObject();
        result.put("hasUnverified", false);
        result.put("unverifiedReceiptIds", "[]");

        try
        {
            java.util.List<String> allReceiptIds = collectAllReceiptIds(jsonData);
            java.util.List<String> unverifiedReceiptIds = new java.util.ArrayList<>();

            // 检查每个票据的验真状态
            for (String receiptId : allReceiptIds)
            {
                CyReceiptInfo receipt = receiptInfoService.selectCyReceiptInfoById(receiptId);
                if (isEmployeeReceipt(receipt) && !isReceiptVerified(receipt.getVerifyStatus()))
                {
                    unverifiedReceiptIds.add(receiptId);
                }
            }

            if (!unverifiedReceiptIds.isEmpty())
            {
                result.put("hasUnverified", true);
                result.put("unverifiedReceiptIds", com.alibaba.fastjson.JSON.toJSONString(unverifiedReceiptIds));
            }
        }
        catch (Exception e)
        {
            logger.error("检查票据验真状态失败", e);
        }

        return result;
    }

    /**
     * 更新票据使用状态
     * @param jsonData 前端提交的数据
     * @param useStatus 使用状态：0-待使用，1-报销中，2-已报销，3-已退回
     */
    private void updateReceiptUseStatus(JSONObject jsonData, String useStatus)
    {
        try
        {
            java.util.List<String> allReceiptIds = collectAllReceiptIds(jsonData);

            // 批量更新票据使用状态
            for (String receiptId : allReceiptIds)
            {
                CyReceiptInfo receipt = receiptInfoService.selectCyReceiptInfoById(receiptId);
                if (isEmployeeReceipt(receipt))
                {
                    receipt.setUseStatus(useStatus);
                    receiptInfoService.updateCyReceiptInfo(receipt);
                }
            }

            logger.info("更新票据使用状态完成，共{}张票据，状态：{}", allReceiptIds.size(), useStatus);
        }
        catch (Exception e)
        {
            logger.error("更新票据使用状态失败", e);
        }
    }

    private java.util.List<String> collectAllReceiptIds(JSONObject jsonData)
    {
        java.util.LinkedHashSet<String> receiptIds = new java.util.LinkedHashSet<>();

        JSONObject categoriesData = jsonData.getJSONObject("categoriesData");
        if (categoriesData != null)
        {
            for (String key : categoriesData.keySet())
            {
                JSONObject categoryData = categoriesData.getJSONObject(key);
                if (categoryData != null && categoryData.containsKey("receipts"))
                {
                    com.alibaba.fastjson.JSONArray receipts = categoryData.getJSONArray("receipts");
                    if (receipts != null)
                    {
                        for (int i = 0; i < receipts.size(); i++)
                        {
                            receiptIds.add(receipts.getString(i));
                        }
                    }
                }
            }
        }

        appendReceiptIdsFromEntries(receiptIds, jsonData.getJSONArray("tripInfoList"));
        appendReceiptIdsFromEntries(receiptIds, jsonData.getJSONArray("lodgingInfoList"));

        return new java.util.ArrayList<>(receiptIds);
    }

    private void appendReceiptIdsFromEntries(java.util.Set<String> receiptIds, com.alibaba.fastjson.JSONArray entryList)
    {
        if (entryList == null)
        {
            return;
        }

        for (int i = 0; i < entryList.size(); i++)
        {
            JSONObject entry = entryList.getJSONObject(i);
            com.alibaba.fastjson.JSONArray receipts = entry.getJSONArray("receipts");
            if (receipts == null)
            {
                continue;
            }

            for (int j = 0; j < receipts.size(); j++)
            {
                JSONObject receipt = receipts.getJSONObject(j);
                if (receipt != null && StringUtils.isNotEmpty(receipt.getString("id")))
                {
                    receiptIds.add(receipt.getString("id"));
                }
            }
        }
    }

    /**
     * 保存类目明细
     */
    private void saveCategoryDetails(String applicationId, JSONObject jsonData)
    {
        try
        {
            JSONObject categoriesData = jsonData.getJSONObject("categoriesData");
            if (categoriesData == null)
            {
                categoriesData = new JSONObject();
                logger.warn("保存类目明细：categoriesData为空，将按企业启用类目生成空明细，applicationId={}", applicationId);
            }

            // 查询企业的所有差旅类目配置
            String companyId = jsonData.getString("companyId");
            if (StringUtils.isEmpty(companyId))
            {
                CyReimbApplication application = reimbApplicationMapper.selectCyReimbApplicationById(applicationId);
                if (application != null)
                {
                    companyId = application.getCompanyId();
                }
            }

            if (StringUtils.isEmpty(companyId))
            {
                logger.warn("保存类目明细失败：companyId为空，applicationId={}", applicationId);
                return;
            }

            List<CyCompanyTravelCategory> categories = travelCategoryMapper.selectByCompanyId(companyId);
            logger.info("企业查询到{}个差旅类目配置", categories != null ? categories.size() : 0);
            if (categories == null || categories.isEmpty())
            {
                logger.warn("保存类目明细失败：企业未配置差旅类目，companyId={}, applicationId={}", companyId, applicationId);
                return;
            }

            java.util.List<CyReimbCategoryDetail> detailList = new java.util.ArrayList<>();
            Map<String, String> categoryLabelMap = getTravelCategoryLabelMap();

            for (CyCompanyTravelCategory category : categories)
            {
                JSONObject categoryData = categoriesData.getJSONObject(category.getCategoryCode());
                if (categoryData == null)
                {
                    categoryData = new JSONObject();
                }

                CyReimbCategoryDetail detail = new CyReimbCategoryDetail();
                detail.setId(IdUtils.fastSimpleUUID());
                detail.setApplicationId(applicationId);
                detail.setCategoryCode(category.getCategoryCode());
                detail.setCategoryName(resolveTravelCategoryName(category, categoryLabelMap));
                detail.setConfigType(isTransportCategory(category.getCategoryCode()) ? "2" : category.getConfigType());

                if (isLimitCategory(category))
                {
                    // 限额类型
                    java.util.List<String> categoryReceiptIds;
                    if ("transport".equals(category.getCategoryCode()))
                    {
                        categoryReceiptIds = collectReceiptIdsFromEntries(jsonData.getJSONArray("tripInfoList"));
                        if (categoryReceiptIds.isEmpty())
                        {
                            categoryReceiptIds = collectReceiptIdsFromCategoryData(categoryData);
                        }
                    }
                    else if ("accommodation".equals(category.getCategoryCode()))
                    {
                        categoryReceiptIds = collectReceiptIdsFromEntries(jsonData.getJSONArray("lodgingInfoList"));
                        if (categoryReceiptIds.isEmpty())
                        {
                            categoryReceiptIds = collectReceiptIdsFromCategoryData(categoryData);
                        }
                    }
                    else
                    {
                        categoryReceiptIds = collectReceiptIdsFromCategoryData(categoryData);
                    }

                    if (!categoryReceiptIds.isEmpty())
                    {
                        detail.setReceiptIds(com.alibaba.fastjson.JSON.toJSONString(categoryReceiptIds));
                        detail.setReceiptCount(categoryReceiptIds.size());
                    }
                    else
                    {
                        detail.setReceiptCount(0);
                    }

                    BigDecimal receiptTotalAmount;
                    if ("transport".equals(category.getCategoryCode()) || "accommodation".equals(category.getCategoryCode()))
                    {
                        receiptTotalAmount = calculateReceiptAmount(category.getCategoryCode(), categoryData,
                                jsonData.getJSONArray("tripInfoList"), jsonData.getJSONArray("lodgingInfoList"));
                    }
                    else
                    {
                        receiptTotalAmount = categoryData.getBigDecimal("totalAmount");
                    }
                    detail.setReceiptTotalAmount(receiptTotalAmount != null ? receiptTotalAmount : BigDecimal.ZERO);
                    BigDecimal manualAmount = isTransportCategory(category.getCategoryCode())
                            ? detail.getReceiptTotalAmount() : categoryData.getBigDecimal("manualAmount");
                    if (manualAmount != null)
                    {
                        detail.setActualMaxAmount(manualAmount);
                    }

                    // 限额信息
                    detail.setLimitPerDay(BigDecimal.ZERO);
                    if (isTransportCategory(category.getCategoryCode()))
                    {
                        detail.setPolicyMaxAmount(detail.getReceiptTotalAmount());
                        detail.setActualMaxAmount(detail.getReceiptTotalAmount());
                    }
                    else if ("1".equals(category.getLimitType()))
                    {
                        detail.setLimitPerDay(category.getUnifiedLimit() != null ? category.getUnifiedLimit() : BigDecimal.ZERO);
                    }
                    else if ("2".equals(category.getLimitType()))
                    {
                        String destinationCity = jsonData.getString("destinationCity");
                        if (StringUtils.isNotEmpty(destinationCity))
                        {
                            detail.setLimitPerDay(getCityLimit(category.getId(), destinationCity));
                        }
                    }

                    if ("accommodation".equals(category.getCategoryCode()))
                    {
                        detail.setLimitPerDay(resolveAccommodationDisplayLimitPerDay(category, jsonData.getJSONArray("lodgingInfoList")));
                    }

                    // 重新计算政策最大额和实际最大额
                    String startDate = jsonData.getString("startDate");
                    String endDate = jsonData.getString("endDate");
                    if (StringUtils.isNotEmpty(startDate) && StringUtils.isNotEmpty(endDate))
                    {
                        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
                        java.util.Date start = sdf.parse(startDate);
                        java.util.Date end = sdf.parse(endDate);
                        long diffInMillis = end.getTime() - start.getTime();
                        int days = (int) (diffInMillis / (1000 * 60 * 60 * 24)) + 1;

                        BigDecimal policyMaxAmount;
                        if (isTransportCategory(category.getCategoryCode()))
                        {
                            policyMaxAmount = detail.getReceiptTotalAmount();
                        }
                        else if ("accommodation".equals(category.getCategoryCode()))
                        {
                            policyMaxAmount = calculateAccommodationPolicyMax(category, jsonData.getJSONArray("lodgingInfoList"), days);
                        }
                        else
                        {
                            BigDecimal limitPerDay = detail.getLimitPerDay() != null ? detail.getLimitPerDay() : BigDecimal.ZERO;
                            policyMaxAmount = limitPerDay.multiply(new BigDecimal(days));
                        }
                        detail.setPolicyMaxAmount(policyMaxAmount);

                        if (isTransportCategory(category.getCategoryCode()))
                        {
                            detail.setActualMaxAmount(detail.getReceiptTotalAmount());
                        }
                        else if (detail.getActualMaxAmount() == null)
                        {
                            BigDecimal actualMaxAmount = policyMaxAmount.min(detail.getReceiptTotalAmount());
                            detail.setActualMaxAmount(actualMaxAmount);
                        }
                    }
                }
                else if ("1".equals(category.getConfigType()))
                {
                    // 补助类型
                    BigDecimal subsidyPerDay = category.getAmount() != null ? category.getAmount() : BigDecimal.ZERO;
                    detail.setSubsidyPerDay(subsidyPerDay);
                    BigDecimal manualSubsidyAmount = categoryData.getBigDecimal("manualAmount") != null ?
                            categoryData.getBigDecimal("manualAmount") : BigDecimal.ZERO;
                    detail.setManualSubsidyAmount(manualSubsidyAmount);
                    detail.setActualMaxAmount(manualSubsidyAmount);

                    String startDate = jsonData.getString("startDate");
                    String endDate = jsonData.getString("endDate");
                    if (StringUtils.isNotEmpty(startDate) && StringUtils.isNotEmpty(endDate))
                    {
                        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
                        java.util.Date start = sdf.parse(startDate);
                        java.util.Date end = sdf.parse(endDate);
                        long diffInMillis = end.getTime() - start.getTime();
                        int days = (int) (diffInMillis / (1000 * 60 * 60 * 24)) + 1;
                        detail.setPolicyMaxAmount(subsidyPerDay.multiply(new BigDecimal(days)));
                    }
                }

                detailList.add(detail);
            }

            // 批量插入
            if (!detailList.isEmpty())
            {
                logger.info("准备保存{}条类目明细数据", detailList.size());
                reimbCategoryDetailMapper.batchInsertCyReimbCategoryDetail(detailList);
                logger.info("成功保存{}条类目明细数据", detailList.size());
            }
            else
            {
                logger.warn("没有需要保存的类目明细数据");
            }
        }
        catch (Exception e)
        {
            logger.error("保存类目明细失败", e);
        }
    }

    /**
     * 报销历史页面
     */
    @GetMapping("/history")
    public String reimbHistory()
    {
        return "mobile/reimb-history";
    }

    /**
     * 获取员工的报销申请列表
     */
    @GetMapping("/getHistoryList")
    @ResponseBody
    public AjaxResult getHistoryList(@RequestParam String employeeId,
                                     @RequestParam(value = "statusGroup", required = false) String statusGroup)
    {
        try
        {
            if (StringUtils.isEmpty(employeeId))
            {
                return AjaxResult.error("员工ID不能为空");
            }

            // 查询该员工的所有报销申请
            CyReimbApplication queryParam = new CyReimbApplication();
            queryParam.setEmployeeId(employeeId);

            List<CyReimbApplication> list = reimbApplicationMapper.selectCyReimbApplicationList(queryParam);

            // 转换为前端需要的格式
            List<Map<String, Object>> result = new ArrayList<>();
            for (CyReimbApplication app : list)
            {
                if (matchesStatusGroup(app.getStatus(), statusGroup))
                {
                    result.add(buildHistoryItem(app));
                }
            }

            return AjaxResult.success(result);
        }
        catch (Exception e)
        {
            logger.error("获取报销历史失败", e);
            return AjaxResult.error("获取失败：" + e.getMessage());
        }
    }

    /**
     * 获取手机端首页汇总数据
     */
    @GetMapping("/homeSummary")
    @ResponseBody
    public AjaxResult getHomeSummary(@RequestParam String employeeId)
    {
        try
        {
            if (StringUtils.isEmpty(employeeId))
            {
                return AjaxResult.error("员工ID不能为空");
            }

            CyReceiptInfo receiptQuery = new CyReceiptInfo();
            receiptQuery.setEmployeeId(employeeId);
            receiptQuery.setDataSource(CyReceiptInfo.DATA_SOURCE_EMPLOYEE);
            receiptQuery.setVerifyStatus("0");
            receiptQuery.setStatus("0");
            int unverifiedReceiptCount = receiptInfoMapper.selectCyReceiptInfoList(receiptQuery).size();

            CyReimbApplication appQuery = new CyReimbApplication();
            appQuery.setEmployeeId(employeeId);
            List<CyReimbApplication> applications = reimbApplicationMapper.selectCyReimbApplicationList(appQuery);

            int rejectedApplicationCount = 0;
            Map<String, Object> latestApplication = null;
            for (CyReimbApplication app : applications)
            {
                if (isRejectedStatus(app.getStatus()))
                {
                    rejectedApplicationCount++;
                }
                if (latestApplication == null)
                {
                    latestApplication = buildHistoryItem(app);
                }
            }

            Map<String, Object> result = new HashMap<>();
            result.put("unverifiedReceiptCount", unverifiedReceiptCount);
            result.put("rejectedApplicationCount", rejectedApplicationCount);
            result.put("latestApplication", latestApplication);
            return AjaxResult.success(result);
        }
        catch (Exception e)
        {
            logger.error("获取首页汇总失败", e);
            return AjaxResult.error("获取失败：" + e.getMessage());
        }
    }

    private Map<String, Object> buildHistoryItem(CyReimbApplication app)
    {
        Map<String, Object> item = new HashMap<>();
        item.put("id", app.getId());
        item.put("applicationNo", app.getApplicationNo());
        item.put("title", app.getTitle());
        item.put("reimbType", app.getReimbType());
        item.put("reimbTypeText", getReimbTypeText(app.getReimbType()));
        item.put("totalAmount", app.getTotalAmount());
        item.put("status", app.getStatus());
        item.put("statusText", getStatusText(app.getStatus()));
        item.put("createTime", app.getCreateTime());
        item.put("approveTime", app.getApproveTime());
        return item;
    }

    private boolean matchesStatusGroup(String status, String statusGroup)
    {
        if (StringUtils.isEmpty(statusGroup) || "all".equals(statusGroup))
        {
            return true;
        }
        if ("pending".equals(statusGroup))
        {
            return isRejectedStatus(status);
        }
        if ("processing".equals(statusGroup))
        {
            return !"finished".equals(status) && !isRejectedStatus(status);
        }
        if ("finished".equals(statusGroup))
        {
            return "finished".equals(status);
        }
        return true;
    }

    private boolean isRejectedStatus(String status)
    {
        return "rejectedB".equals(status) || "rejectedC".equals(status);
    }

    /**
     * 获取状态文本
     */
    private String getStatusText(String status)
    {
        if (StringUtils.isEmpty(status))
        {
            return "";
        }

        switch (status)
        {
            case "draft":
                return "草稿";
            case "submitted":
                return "已提交";
            case "approvedB":
                return "处理中";
            case "rejectedB":
                return "已退回";
            case "approvedC":
                return "处理中";
            case "rejectedC":
                return "已退回";
            case "settlement":
                return "结算单";
            case "cancelled":
                return "已取消";
            case "finished":
                return "已完成";
            default:
                return status;
        }
    }

    /**
     * 获取票据验真状态文本
     */
    private String getVerifyStatusText(String verifyStatus)
    {
        if (StringUtils.isEmpty(verifyStatus))
        {
            return "未知";
        }

        switch (verifyStatus)
        {
            case "0":
                return "待验真";
            case "1":
                return "已验真";
            case "2":
                return "验真失败";
            case "3":
                return "已收到纸质票";
            case "4":
                return "无需纸质票";
            default:
                return "未知";
        }
    }

    private boolean isReceiptVerified(String verifyStatus)
    {
        return "1".equals(verifyStatus) || "3".equals(verifyStatus);
    }

    private boolean isEmployeeReceipt(CyReceiptInfo receipt)
    {
        if (receipt == null || !CyReceiptInfo.DATA_SOURCE_EMPLOYEE.equals(receipt.getDataSource()))
        {
            return false;
        }
        Object sessionObj = getRequest().getAttribute(MobileAuthInterceptor.MOBILE_SESSION_ATTRIBUTE);
        if (!(sessionObj instanceof MobileAuthSession))
        {
            return true;
        }
        MobileAuthSession session = (MobileAuthSession) sessionObj;
        return session.getEmployeeId().equals(receipt.getEmployeeId());
    }

    private boolean isCurrentEmployeeApplication(CyReimbApplication application)
    {
        if (application == null)
        {
            return false;
        }
        Object sessionObj = getRequest().getAttribute(MobileAuthInterceptor.MOBILE_SESSION_ATTRIBUTE);
        if (!(sessionObj instanceof MobileAuthSession))
        {
            return true;
        }
        MobileAuthSession session = (MobileAuthSession) sessionObj;
        return session.getEmployeeId().equals(application.getEmployeeId());
    }

    /**
     * 报销详情页面
     */
    @GetMapping("/detail")
    public String reimbDetail()
    {
        return "mobile/reimb-detail";
    }

    /**
     * 获取报销申请详情
     */
    @GetMapping("/getDetail")
    @ResponseBody
    public AjaxResult getDetail(@RequestParam String id)
    {
        try
        {
            if (StringUtils.isEmpty(id))
            {
                return AjaxResult.error("申请ID不能为空");
            }

            // 查询申请基本信息
            CyReimbApplication application = reimbApplicationMapper.selectCyReimbApplicationById(id);
            if (application == null)
            {
                return AjaxResult.error("申请不存在");
            }
            if (!isCurrentEmployeeApplication(application))
            {
                return AjaxResult.error("无权访问该申请");
            }

            Map<String, Object> result = new HashMap<>();
            result.put("id", application.getId());
            result.put("applicationNo", application.getApplicationNo());
            result.put("title", application.getTitle());
            result.put("reimbType", application.getReimbType());
            result.put("reimbTypeText", getReimbTypeText(application.getReimbType()));
            result.put("companyName", application.getCompanyName());
            result.put("employeeName", application.getEmployeeName());
            result.put("departureCity", application.getDepartureCity());
            result.put("destinationCity", application.getDestinationCity());
            result.put("startDate", application.getStartDate());
            result.put("endDate", application.getEndDate());
            result.put("days", application.getDays());
            result.put("reason", application.getReason());
            result.put("projectName", application.getProjectName());
            result.put("projectCode", application.getProjectCode());
            result.put("loanAmount", application.getLoanAmount());
            result.put("bankAccountName", application.getBankAccountName());
            result.put("bankName", application.getBankName());
            result.put("paySysBankCode", application.getPaySysBankCode());
            result.put("bankCardNo", application.getBankCardNo());
            result.put("receiptTotalAmount", application.getReceiptTotalAmount());
            result.put("reimburseAmount", application.getReimburseAmount());
            result.put("subsidyAmount", application.getSubsidyAmount());
            result.put("totalAmount", application.getTotalAmount());
            result.put("status", application.getStatus());
            result.put("statusText", getStatusText(application.getStatus()));
            result.put("createTime", application.getCreateTime());
            result.put("submitTime", application.getSubmitTime());
            result.put("approveTime", application.getApproveTime());
            result.put("approverId", application.getApproverId());
            result.put("approveRemark", application.getApproveRemark());
            result.put("attachments", reimbAttachmentMapper.selectByApplicationId(id));

            // 查询费用明细
            List<CyReimbCategoryDetail> categoryDetails = reimbCategoryDetailMapper.selectCyReimbCategoryDetailByApplicationId(id);
            List<Map<String, Object>> detailList = new ArrayList<>();
            for (CyReimbCategoryDetail detail : categoryDetails)
            {
                Map<String, Object> item = new HashMap<>();
                item.put("categoryCode", detail.getCategoryCode());
                item.put("categoryName", detail.getCategoryName());
                item.put("configType", detail.getConfigType());
                item.put("noLimit", isTransportCategory(detail.getCategoryCode()));
                item.put("receiptCount", detail.getReceiptCount());
                item.put("receiptTotalAmount", detail.getReceiptTotalAmount());
                item.put("policyMaxAmount", detail.getPolicyMaxAmount());
                item.put("actualMaxAmount", detail.getActualMaxAmount());
                item.put("subsidyPerDay", detail.getSubsidyPerDay());
                item.put("manualSubsidyAmount", detail.getManualSubsidyAmount());

                // 查询该类目的票据列表
                List<Map<String, Object>> receiptList = new ArrayList<>();
                if (StringUtils.isNotEmpty(detail.getReceiptIds()))
                {
                    try
                    {
                        com.alibaba.fastjson.JSONArray receiptIdsArray = com.alibaba.fastjson.JSONArray.parseArray(detail.getReceiptIds());
                        for (int i = 0; i < receiptIdsArray.size(); i++)
                        {
                            String receiptId = receiptIdsArray.getString(i);
                            CyReceiptInfo receipt = receiptInfoMapper.selectCyReceiptInfoById(receiptId);
                            if (isEmployeeReceipt(receipt))
                            {
                                Map<String, Object> receiptInfo = new HashMap<>();
                                receiptInfo.put("id", receipt.getId());
                                receiptInfo.put("invoiceNumber", receipt.getInvoiceNumber());
                                receiptInfo.put("totalAmount", receipt.getTotalAmount());
                                receiptInfo.put("verifyStatus", receipt.getVerifyStatus());
                                receiptInfo.put("verifyStatusText", getVerifyStatusText(receipt.getVerifyStatus()));
                                receiptInfo.put("imageUrl", receipt.getImageUrl());
                                receiptInfo.put("invoiceDate", receipt.getInvoiceDate());
                                receiptInfo.put("sellerName", receipt.getSellerName());
                                receiptList.add(receiptInfo);
                            }
                        }
                    }
                    catch (Exception e)
                    {
                        logger.error("解析票据ID失败", e);
                    }
                }
                item.put("receipts", receiptList);

                detailList.add(item);
            }
            result.put("categoryDetails", detailList);

            // 查询行程信息列表
            List<CyReimbTripInfo> tripInfoList = tripInfoService.selectCyReimbTripInfoByApplicationId(id);
            List<Map<String, Object>> tripList = new ArrayList<>();
            for (CyReimbTripInfo trip : tripInfoList)
            {
                Map<String, Object> tripItem = new HashMap<>();
                tripItem.put("id", trip.getId());
                tripItem.put("tripType", trip.getTripType());
                tripItem.put("departureCity", trip.getDepartureCity());
                tripItem.put("destinationCity", trip.getDestinationCity());
                tripItem.put("trainFlightNumber", trip.getTrainFlightNumber());
                tripItem.put("seatInfo", trip.getSeatInfo());
                tripItem.put("ticketPrice", trip.getTicketPrice());
                tripItem.put("departureTime", trip.getDepartureTime());
                tripItem.put("arrivalTime", trip.getArrivalTime());
                tripList.add(tripItem);
            }
            result.put("tripInfoList", tripList);

            List<CyReimbLodgingInfo> lodgingInfoList = lodgingInfoService.selectCyReimbLodgingInfoByApplicationId(id);
            List<Map<String, Object>> lodgingList = new ArrayList<>();
            java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd");
            for (CyReimbLodgingInfo lodging : lodgingInfoList)
            {
                Map<String, Object> lodgingItem = new HashMap<>();
                lodgingItem.put("id", lodging.getId());
                lodgingItem.put("location", lodging.getLocation());
                lodgingItem.put("locationCode", lodging.getLocationCode());
                lodgingItem.put("hotelName", lodging.getHotelName());
                if (lodging.getCheckInDate() != null)
                {
                    lodgingItem.put("checkInDate", dateFormat.format(lodging.getCheckInDate()));
                }
                if (lodging.getCheckOutDate() != null)
                {
                    lodgingItem.put("checkOutDate", dateFormat.format(lodging.getCheckOutDate()));
                }

                List<Map<String, Object>> receiptList = new ArrayList<>();
                if (StringUtils.isNotEmpty(lodging.getReceiptIds()))
                {
                    try
                    {
                        com.alibaba.fastjson.JSONArray receiptIdsArray = com.alibaba.fastjson.JSONArray.parseArray(lodging.getReceiptIds());
                        for (int i = 0; i < receiptIdsArray.size(); i++)
                        {
                            String receiptId = receiptIdsArray.getString(i);
                            CyReceiptInfo receipt = receiptInfoMapper.selectCyReceiptInfoById(receiptId);
                            if (isEmployeeReceipt(receipt))
                            {
                                Map<String, Object> receiptInfo = new HashMap<>();
                                receiptInfo.put("id", receipt.getId());
                                receiptInfo.put("receiptType", receipt.getReceiptType());
                                receiptInfo.put("invoiceNumber", receipt.getInvoiceNumber());
                                receiptInfo.put("amount", receipt.getAmount());
                                receiptInfo.put("totalAmount", receipt.getTotalAmount());
                                receiptInfo.put("verifyStatus", receipt.getVerifyStatus());
                                receiptInfo.put("imageUrl", receipt.getImageUrl());
                                receiptList.add(receiptInfo);
                            }
                        }
                    }
                    catch (Exception e)
                    {
                        logger.error("解析住宿票据ID失败", e);
                    }
                }
                lodgingItem.put("receipts", receiptList);
                lodgingList.add(lodgingItem);
            }
            result.put("lodgingInfoList", lodgingList);

            return AjaxResult.success(result);
        }
        catch (Exception e)
        {
            logger.error("获取报销详情失败", e);
            return AjaxResult.error("获取失败：" + e.getMessage());
        }
    }

    /**
     * 关闭报销申请
     */
    @PostMapping("/close")
    @ResponseBody
    public AjaxResult closeApplication(@RequestParam String id, @RequestParam String employeeId)
    {
        try
        {
            if (StringUtils.isEmpty(id))
            {
                return AjaxResult.error("申请ID不能为空");
            }

            // 查询申请信息
            CyReimbApplication application = reimbApplicationMapper.selectCyReimbApplicationById(id);
            if (application == null)
            {
                return AjaxResult.error("申请不存在");
            }
            if (!isCurrentEmployeeApplication(application))
            {
                return AjaxResult.error("无权操作该申请");
            }

            // 只有被拒绝的申请才能关闭
            if (!"rejectedB".equals(application.getStatus()) && !"rejectedC".equals(application.getStatus()))
            {
                return AjaxResult.error("只能关闭被拒绝的申请");
            }

            // 更新申请状态为已取消
            CyReimbApplication updateApp = new CyReimbApplication();
            updateApp.setId(id);
            updateApp.setStatus("cancelled");
            updateApp.setUpdateTime(new java.util.Date());
            reimbApplicationMapper.updateCyReimbApplication(updateApp);

            // 将关联的票据使用状态改为“0”（待使用）
            List<CyReimbCategoryDetail> categoryDetails = reimbCategoryDetailMapper.selectCyReimbCategoryDetailByApplicationId(id);
            for (CyReimbCategoryDetail detail : categoryDetails)
            {
                if (StringUtils.isNotEmpty(detail.getReceiptIds()))
                {
                    try
                    {
                        com.alibaba.fastjson.JSONArray receiptIdsArray = com.alibaba.fastjson.JSONArray.parseArray(detail.getReceiptIds());
                        for (int i = 0; i < receiptIdsArray.size(); i++)
                        {
                            String receiptId = receiptIdsArray.getString(i);
                            CyReceiptInfo receipt = receiptInfoMapper.selectCyReceiptInfoById(receiptId);
                            if (isEmployeeReceipt(receipt))
                            {
                                receipt.setUseStatus("0");
                                receiptInfoMapper.updateCyReceiptInfo(receipt);
                            }
                        }
                    }
                    catch (Exception e)
                    {
                        logger.error("解析票据ID失败", e);
                    }
                }
            }

            // 记录流程日志
            processLogService.recordProcessLog(
                    id,
                    application.getApplicationNo(),
                    "close",
                    application.getStatus(),
                    "cancelled",
                    employeeId,
                    application.getEmployeeName(),
                    "employee",
                    "员工关闭报销申请"
            );

            logger.info("员工{}关闭了报销申请{}", employeeId, id);
            return AjaxResult.success("关闭成功");
        }
        catch (Exception e)
        {
            logger.error("关闭报销申请失败", e);
            return AjaxResult.error("关闭失败：" + e.getMessage());
        }
    }

    /**
     * 重新提交报销申请
     */
    /**
     * 重新提交报销申请
     */
    @PostMapping("/resubmit")
    @ResponseBody
    public AjaxResult resubmitApplication(@RequestBody JSONObject params)
    {
        try
        {
            String id = params.getString("id");
            String employeeId = params.getString("employeeId");

            if (StringUtils.isEmpty(id))
            {
                return AjaxResult.error("申请ID不能为空");
            }

            // 查询申请信息
            CyReimbApplication application = reimbApplicationMapper.selectCyReimbApplicationById(id);
            if (application == null)
            {
                return AjaxResult.error("申请不存在");
            }
            if (!isCurrentEmployeeApplication(application))
            {
                return AjaxResult.error("无权操作该申请");
            }

            // 只有被拒绝或已取消的申请才能重新提交
            if (!"rejectedB".equals(application.getStatus()) &&
                    !"rejectedC".equals(application.getStatus()) &&
                    !"cancelled".equals(application.getStatus()))
            {
                return AjaxResult.error("当前状态不允许重新提交");
            }

            // 获取新的票据数据
            JSONObject categoriesData = params.getJSONObject("categoriesData");

            // 收集所有新的票据ID
            java.util.Set<String> newReceiptIds = new java.util.HashSet<>();
            if (categoriesData != null)
            {
                for (String key : categoriesData.keySet())
                {
                    JSONObject categoryData = categoriesData.getJSONObject(key);
                    if (categoryData != null && categoryData.containsKey("receipts"))
                    {
                        com.alibaba.fastjson.JSONArray receipts = categoryData.getJSONArray("receipts");
                        if (receipts != null)
                        {
                            for (int i = 0; i < receipts.size(); i++)
                            {
                                newReceiptIds.add(receipts.getString(i));
                            }
                        }
                    }
                }
            }

            // 查询原有的票据ID
            appendReceiptIdsFromEntries(newReceiptIds, params.getJSONArray("tripInfoList"));
            appendReceiptIdsFromEntries(newReceiptIds, params.getJSONArray("lodgingInfoList"));

            java.util.Set<String> oldReceiptIds = new java.util.HashSet<>();
            List<CyReimbCategoryDetail> oldCategoryDetails = reimbCategoryDetailMapper.selectCyReimbCategoryDetailByApplicationId(id);
            for (CyReimbCategoryDetail detail : oldCategoryDetails)
            {
                if (StringUtils.isNotEmpty(detail.getReceiptIds()))
                {
                    try
                    {
                        com.alibaba.fastjson.JSONArray receiptIdsArray = com.alibaba.fastjson.JSONArray.parseArray(detail.getReceiptIds());
                        for (int i = 0; i < receiptIdsArray.size(); i++)
                        {
                            oldReceiptIds.add(receiptIdsArray.getString(i));
                        }
                    }
                    catch (Exception e)
                    {
                        logger.error("解析票据ID失败", e);
                    }
                }
            }

            // 找出被移除的票据（原有但新的中没有）
            java.util.Set<String> removedReceiptIds = new java.util.HashSet<>(oldReceiptIds);
            removedReceiptIds.removeAll(newReceiptIds);

            // 找出新增的票据（新的中有但原有中没有）
            java.util.Set<String> addedReceiptIds = new java.util.HashSet<>(newReceiptIds);
            addedReceiptIds.removeAll(oldReceiptIds);

            logger.info("重新提交 - 原有票据: {}, 新票据: {}, 移除: {}, 新增: {}",
                    oldReceiptIds.size(), newReceiptIds.size(), removedReceiptIds.size(), addedReceiptIds.size());

            // 将被移除的票据状态改回“未使用”
            for (String receiptId : removedReceiptIds)
            {
                CyReceiptInfo receipt = receiptInfoMapper.selectCyReceiptInfoById(receiptId);
                if (isEmployeeReceipt(receipt))
                {
                    receipt.setUseStatus("0");  // 未使用
                    receiptInfoMapper.updateCyReceiptInfo(receipt);
                    logger.info("票据{}状态改为未使用", receipt.getInvoiceNumber());
                }
            }

            // 更新申请基本信息
            CyReimbApplication updateApp = new CyReimbApplication();
            updateApp.setId(id);
            ClientCompanyConfig createFieldConfig = companyConfigMapper.selectByCompanyId(application.getCompanyId());

            // 更新基本字段
            if (params.containsKey("reimbType")) {
                updateApp.setReimbType(params.getString("reimbType"));
            }
            if (params.containsKey("departureCity")) {
                updateApp.setDepartureCity(params.getString("departureCity"));
            }
            if (params.containsKey("destinationCity")) {
                updateApp.setDestinationCity(params.getString("destinationCity"));
            }
            if (params.containsKey("startDate")) {
                String startDateStr = params.getString("startDate");
                if (StringUtils.isNotEmpty(startDateStr)) {
                    try {
                        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
                        updateApp.setStartDate(sdf.parse(startDateStr));
                    } catch (Exception e) {
                        logger.error("解析开始日期失败", e);
                    }
                }
            }
            if (params.containsKey("endDate")) {
                String endDateStr = params.getString("endDate");
                if (StringUtils.isNotEmpty(endDateStr)) {
                    try {
                        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
                        updateApp.setEndDate(sdf.parse(endDateStr));
                    } catch (Exception e) {
                        logger.error("解析结束日期失败", e);
                    }
                }
            }
            if (params.containsKey("reason")) {
                updateApp.setReason(params.getString("reason"));
            }
            if (isCreateFieldEnabled(createFieldConfig, "projectName") && params.containsKey("projectName")) {
                updateApp.setProjectName(params.getString("projectName"));
            }
            if (isCreateFieldEnabled(createFieldConfig, "projectCode") && params.containsKey("projectCode")) {
                updateApp.setProjectCode(params.getString("projectCode"));
            }
            if (isCreateFieldEnabled(createFieldConfig, "loanAmount") && params.containsKey("loanAmount")) {
                updateApp.setLoanAmount(params.getBigDecimal("loanAmount") != null ? params.getBigDecimal("loanAmount") : BigDecimal.ZERO);
            }
            JSONObject bankInfo = params.getJSONObject("bankInfo");
            if (bankInfo != null)
            {
                updateApp.setBankAccountName(bankInfo.getString("accountName"));
                updateApp.setBankName(bankInfo.getString("bankName"));
                updateApp.setPaySysBankCode(resolvePaySysBankCode(bankInfo));
                updateApp.setBankCardNo(bankInfo.getString("bankCardNo"));
            }
            
            // 处理报销金额和补助金额
            java.math.BigDecimal reimburseAmount = null;
            java.math.BigDecimal subsidyAmount = null;
            
            reimburseAmount = calculateSubmittedReimburseAmount(application.getCompanyId(), params);
            updateApp.setReimburseAmount(reimburseAmount);
            if (params.containsKey("subsidyAmount")) {
                Object subsidyAmountObj = params.get("subsidyAmount");
                if (subsidyAmountObj != null) {
                    subsidyAmount = new java.math.BigDecimal(subsidyAmountObj.toString());
                    updateApp.setSubsidyAmount(subsidyAmount);
                }
            }
            if (subsidyAmount == null || BigDecimal.ZERO.compareTo(subsidyAmount) == 0)
            {
                subsidyAmount = calculateSubmittedCategoryAmount(application.getCompanyId(), params, "1");
                updateApp.setSubsidyAmount(subsidyAmount);
            }
            
            // 计算总金额 = 报销金额 + 补助金额
            if (reimburseAmount != null || subsidyAmount != null) {
                java.math.BigDecimal totalAmount = (reimburseAmount != null ? reimburseAmount : java.math.BigDecimal.ZERO)
                    .add(subsidyAmount != null ? subsidyAmount : java.math.BigDecimal.ZERO);
                updateApp.setTotalAmount(totalAmount);
            }

            BigDecimal receiptTotalAmount = calculateSubmittedReceiptTotal(application.getCompanyId(), params);
            updateApp.setReceiptTotalAmount(receiptTotalAmount);
            updateApp.setStatus("submitted");
            updateApp.setSubmitTime(new java.util.Date());
            updateApp.setUpdateTime(new java.util.Date());

            // 执行规则校验，获取校验结果
            JSONObject validationData = performValidation(application.getCompanyId(), params);

            // 设置校验结果
            updateApp.setValidationStatus(validationData.getString("overallStatus"));
            updateApp.setReimburseValidationStatus(validationData.getString("reimburseStatus"));
            updateApp.setSubsidyValidationStatus(validationData.getString("subsidyStatus"));
            updateApp.setMaxReimburseAmount(validationData.getBigDecimal("maxReimburseAmount"));
            updateApp.setMaxSubsidyAmount(validationData.getBigDecimal("maxSubsidyAmount"));
            updateApp.setValidationDetail(validationData.toJSONString());

            // 检查票据验真状态
            JSONObject receiptCheckData = checkReceiptVerifyStatusInternal(params);
            updateApp.setHasUnverifiedReceipt(receiptCheckData.getBooleanValue("hasUnverified") ? 1 : 0);
            updateApp.setNeedMailReceipt(receiptCheckData.getBooleanValue("hasUnverified") ? 1 : 0);
            updateApp.setUnverifiedReceiptIds(receiptCheckData.getString("unverifiedReceiptIds"));

            reimbApplicationMapper.updateCyReimbApplication(updateApp);

            // 删除旧的类目明细
            reimbCategoryDetailMapper.deleteCyReimbCategoryDetailByApplicationId(id);
            // 保存类目明细
            saveCategoryDetails(application.getId(), params);

            // 覆盖保存行程和住宿明细
            tripInfoService.deleteCyReimbTripInfoByApplicationId(id);
            lodgingInfoService.deleteCyReimbLodgingInfoByApplicationId(id);
            saveTripInfo(id, params, employeeId);
            saveLodgingInfo(id, params, employeeId);

            // 更新票据使用状态为“报销中” 
            updateReceiptUseStatus(params, "1");

            String attachmentToken = params.getString("attachmentToken");
            if (StringUtils.isNotEmpty(attachmentToken))
            {
                reimbAttachmentMapper.bindUploadToken(attachmentToken, id, application.getCompanyId(), employeeId);
            }

            // 保留的票据状态保持“报销中”不变，无需处理

            // 记录流程日志
            processLogService.recordProcessLog(
                    id,
                    application.getApplicationNo(),
                    "resubmit",
                    application.getStatus(),
                    "submitted",
                    employeeId,
                    application.getEmployeeName(),
                    "employee",
                    "员工重新提交报销申请"
            );

            logger.info("员工{}重新提交了报销申请{}", employeeId, id);
            return AjaxResult.success("提交成功");
        }
        catch (Exception e)
        {
            logger.error("重新提交报销申请失败", e);
            return AjaxResult.error("提交失败：" + e.getMessage());
        }
    }

    /**
     * 获取报销申请编辑数据（用于重新提交）
     */
    @GetMapping("/getEditData")
    @ResponseBody
    public AjaxResult getEditData(@RequestParam String id)
    {
        try
        {
            if (StringUtils.isEmpty(id))
            {
                return AjaxResult.error("申请ID不能为空");
            }

            // 查询申请基本信息
            CyReimbApplication application = reimbApplicationMapper.selectCyReimbApplicationById(id);
            if (application == null)
            {
                return AjaxResult.error("申请不存在");
            }
            if (!isCurrentEmployeeApplication(application))
            {
                return AjaxResult.error("无权访问该申请");
            }

            Map<String, Object> result = new HashMap<>();
            result.put("id", application.getId());
            result.put("applicationNo", application.getApplicationNo());
            result.put("title", application.getTitle());
            result.put("reimbType", application.getReimbType());
            result.put("departureCity", application.getDepartureCity());
            result.put("destinationCity", application.getDestinationCity());
            result.put("startDate", application.getStartDate());
            result.put("endDate", application.getEndDate());
            result.put("days", application.getDays());
            result.put("reason", application.getReason());
            result.put("projectName", application.getProjectName());
            result.put("projectCode", application.getProjectCode());
            result.put("loanAmount", application.getLoanAmount());
            result.put("bankAccountName", application.getBankAccountName());
            result.put("bankName", application.getBankName());
            result.put("paySysBankCode", application.getPaySysBankCode());
            result.put("bankCardNo", application.getBankCardNo());
            result.put("companyId", application.getCompanyId());
            result.put("companyName", application.getCompanyName());
            result.put("employeeId", application.getEmployeeId());
            result.put("employeeName", application.getEmployeeName());
            result.put("createFieldConfig", buildCreateFieldConfig(application.getCompanyId()));
            result.put("attachments", reimbAttachmentMapper.selectByApplicationId(id));

            // 查询类目明细和票据信息
            List<CyReimbCategoryDetail> categoryDetails = reimbCategoryDetailMapper.selectCyReimbCategoryDetailByApplicationId(id);
            List<Map<String, Object>> categoryDetailList = new ArrayList<>();

            for (CyReimbCategoryDetail detail : categoryDetails)
            {
                Map<String, Object> item = new HashMap<>();
                item.put("id", detail.getId());
                item.put("categoryCode", detail.getCategoryCode());
                item.put("categoryName", detail.getCategoryName());
                item.put("configType", detail.getConfigType());
                item.put("noLimit", isTransportCategory(detail.getCategoryCode()));
                item.put("policyMaxAmount", detail.getPolicyMaxAmount());
                item.put("subsidyPerDay", detail.getSubsidyPerDay());
                item.put("manualSubsidyAmount", detail.getManualSubsidyAmount());
                item.put("actualMaxAmount", detail.getActualMaxAmount());
                item.put("receiptTotalAmount", detail.getReceiptTotalAmount());
                item.put("receiptCount", detail.getReceiptCount());

                // 解析票据ID列表
                List<Map<String, Object>> receiptList = new ArrayList<>();
                if (StringUtils.isNotEmpty(detail.getReceiptIds()))
                {
                    try
                    {
                        com.alibaba.fastjson.JSONArray receiptIdsArray = com.alibaba.fastjson.JSONArray.parseArray(detail.getReceiptIds());
                        for (int i = 0; i < receiptIdsArray.size(); i++)
                        {
                            String receiptId = receiptIdsArray.getString(i);
                            CyReceiptInfo receipt = receiptInfoMapper.selectCyReceiptInfoById(receiptId);
                            if (isEmployeeReceipt(receipt))
                            {
                                Map<String, Object> receiptInfo = new HashMap<>();
                                receiptInfo.put("id", receipt.getId());
                                receiptInfo.put("receiptType", receipt.getReceiptType());
                                receiptInfo.put("receiptCategory", receipt.getReceiptCategory());
                                receiptInfo.put("invoiceNumber", receipt.getInvoiceNumber());
                                receiptInfo.put("amount", receipt.getAmount());
                                receiptInfo.put("totalAmount", receipt.getTotalAmount());
                                receiptInfo.put("verifyStatus", receipt.getVerifyStatus());
                                receiptInfo.put("useStatus", receipt.getUseStatus());
                                receiptInfo.put("imageUrl", receipt.getImageUrl());
                                receiptList.add(receiptInfo);
                            }
                        }
                    }
                    catch (Exception e)
                    {
                        logger.error("解析票据ID失败", e);
                    }
                }
                item.put("receipts", receiptList);
                categoryDetailList.add(item);
            }
            result.put("categoryDetails", categoryDetailList);

            // 查询行程信息列表
            List<CyReimbTripInfo> tripInfoList = tripInfoService.selectCyReimbTripInfoByApplicationId(id);
            List<Map<String, Object>> tripList = new ArrayList<>();
            for (CyReimbTripInfo trip : tripInfoList)
            {
                Map<String, Object> tripItem = new HashMap<>();
                tripItem.put("id", trip.getId());
                tripItem.put("tripType", trip.getTripType());
                tripItem.put("departureCity", trip.getDepartureCity());
                tripItem.put("destinationCity", trip.getDestinationCity());
                tripItem.put("trainFlightNumber", trip.getTrainFlightNumber());
                tripItem.put("seatInfo", trip.getSeatInfo());
                tripItem.put("ticketPrice", trip.getTicketPrice());
                tripItem.put("receiptId", trip.getReceiptId());
                tripItem.put("receiptIds", trip.getReceiptIds());
                tripItem.put("receiptCount", trip.getReceiptCount());

                List<Map<String, Object>> tripReceiptList = new ArrayList<>();
                java.util.LinkedHashSet<String> tripReceiptIds = new java.util.LinkedHashSet<>();
                if (StringUtils.isNotEmpty(trip.getReceiptIds()))
                {
                    try
                    {
                        com.alibaba.fastjson.JSONArray receiptIdsArray = com.alibaba.fastjson.JSONArray.parseArray(trip.getReceiptIds());
                        for (int i = 0; i < receiptIdsArray.size(); i++)
                        {
                            tripReceiptIds.add(receiptIdsArray.getString(i));
                        }
                    }
                    catch (Exception e)
                    {
                        logger.error("解析行程票据ID失败", e);
                    }
                }
                if (StringUtils.isNotEmpty(trip.getReceiptId()))
                {
                    tripReceiptIds.add(trip.getReceiptId());
                }
                for (String receiptId : tripReceiptIds)
                {
                    CyReceiptInfo receipt = receiptInfoMapper.selectCyReceiptInfoById(receiptId);
                    if (isEmployeeReceipt(receipt))
                    {
                        Map<String, Object> receiptInfo = new HashMap<>();
                        receiptInfo.put("id", receipt.getId());
                        receiptInfo.put("receiptType", receipt.getReceiptType());
                        receiptInfo.put("receiptIndustry", receipt.getReceiptIndustry());
                        receiptInfo.put("invoiceNumber", receipt.getInvoiceNumber());
                        receiptInfo.put("amount", receipt.getAmount());
                        receiptInfo.put("totalAmount", receipt.getTotalAmount());
                        receiptInfo.put("sellerName", receipt.getSellerName());
                        receiptInfo.put("invoiceDate", receipt.getInvoiceDate());
                        tripReceiptList.add(receiptInfo);
                    }
                }
                tripItem.put("receipts", tripReceiptList);
                
                // 格式化时间（精确到小时）
                java.text.SimpleDateFormat timeFormat = new java.text.SimpleDateFormat("yyyy-MM-dd HH");
                if (trip.getDepartureTime() != null) {
                    tripItem.put("departureTime", timeFormat.format(trip.getDepartureTime()));
                }
                if (trip.getArrivalTime() != null) {
                    tripItem.put("arrivalTime", timeFormat.format(trip.getArrivalTime()));
                }
                
                tripList.add(tripItem);
            }
            result.put("tripInfoList", tripList);

            List<CyReimbLodgingInfo> lodgingInfoList = lodgingInfoService.selectCyReimbLodgingInfoByApplicationId(id);
            List<Map<String, Object>> lodgingList = new ArrayList<>();
            java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd");
            for (CyReimbLodgingInfo lodging : lodgingInfoList)
            {
                Map<String, Object> lodgingItem = new HashMap<>();
                lodgingItem.put("id", lodging.getId());
                lodgingItem.put("location", lodging.getLocation());
                lodgingItem.put("locationCode", lodging.getLocationCode());
                lodgingItem.put("hotelName", lodging.getHotelName());
                lodgingItem.put("checkInDate", lodging.getCheckInDate() != null ? dateFormat.format(lodging.getCheckInDate()) : null);
                lodgingItem.put("checkOutDate", lodging.getCheckOutDate() != null ? dateFormat.format(lodging.getCheckOutDate()) : null);

                List<Map<String, Object>> lodgingReceiptList = new ArrayList<>();
                if (StringUtils.isNotEmpty(lodging.getReceiptIds()))
                {
                    try
                    {
                        com.alibaba.fastjson.JSONArray receiptIdsArray = com.alibaba.fastjson.JSONArray.parseArray(lodging.getReceiptIds());
                        for (int i = 0; i < receiptIdsArray.size(); i++)
                        {
                            CyReceiptInfo receipt = receiptInfoMapper.selectCyReceiptInfoById(receiptIdsArray.getString(i));
                            if (isEmployeeReceipt(receipt))
                            {
                                Map<String, Object> receiptInfo = new HashMap<>();
                                receiptInfo.put("id", receipt.getId());
                                receiptInfo.put("receiptType", receipt.getReceiptType());
                                receiptInfo.put("receiptIndustry", receipt.getReceiptIndustry());
                                receiptInfo.put("invoiceNumber", receipt.getInvoiceNumber());
                                receiptInfo.put("amount", receipt.getAmount());
                                receiptInfo.put("totalAmount", receipt.getTotalAmount());
                                receiptInfo.put("sellerName", receipt.getSellerName());
                                receiptInfo.put("invoiceDate", receipt.getInvoiceDate());
                                lodgingReceiptList.add(receiptInfo);
                            }
                        }
                    }
                    catch (Exception e)
                    {
                        logger.error("解析住宿票据ID失败", e);
                    }
                }
                lodgingItem.put("receipts", lodgingReceiptList);
                lodgingList.add(lodgingItem);
            }
            result.put("lodgingInfoList", lodgingList);

            return AjaxResult.success(result);
        }
        catch (Exception e)
        {
            logger.error("获取编辑数据失败", e);
            return AjaxResult.error("获取失败：" + e.getMessage());
        }
    }

    private Map<String, Object> buildCreateFieldConfig(String companyId)
    {
        Map<String, Object> configMap = new HashMap<>();
        ClientCompanyConfig config = StringUtils.isEmpty(companyId) ? null : companyConfigMapper.selectByCompanyId(companyId);
        configMap.put("showProjectName", isCreateFieldEnabled(config, "projectName"));
        configMap.put("showProjectCode", isCreateFieldEnabled(config, "projectCode"));
        configMap.put("showLoanAmount", isCreateFieldEnabled(config, "loanAmount"));
        return configMap;
    }

    private boolean isCreateFieldEnabled(ClientCompanyConfig config, String fieldName)
    {
        if (config == null || StringUtils.isEmpty(fieldName))
        {
            return false;
        }
        if ("projectName".equals(fieldName))
        {
            return "1".equals(config.getShowProjectName());
        }
        if ("projectCode".equals(fieldName))
        {
            return "1".equals(config.getShowProjectCode());
        }
        if ("loanAmount".equals(fieldName))
        {
            return "1".equals(config.getShowLoanAmount());
        }
        return false;
    }

    /**
     * 保存行程信息
     */
    private void saveTripInfo(String applicationId, JSONObject jsonData, String employeeId)
    {
        try
        {
            // 获取前端传来的行程信息列表
            com.alibaba.fastjson.JSONArray tripArray = jsonData.getJSONArray("tripInfoList");
            if (tripArray == null || tripArray.isEmpty())
            {
                logger.info("没有行程信息需要保存");
                return;
            }

            logger.info("开始保存行程信息，数量: {}", tripArray.size());

            // 遍历保存每个行程信息
            for (int i = 0; i < tripArray.size(); i++)
            {
                JSONObject tripJson = tripArray.getJSONObject(i);
                CyReimbTripInfo tripInfo = new CyReimbTripInfo();
                tripInfo.setId(IdUtils.fastSimpleUUID());
                tripInfo.setApplicationId(applicationId);
                tripInfo.setTripType(StringUtils.isEmpty(tripJson.getString("tripType")) ? "1" : tripJson.getString("tripType"));
                tripInfo.setDepartureCity(tripJson.getString("departureCity"));
                tripInfo.setDestinationCity(tripJson.getString("destinationCity"));
                tripInfo.setTrainFlightNumber(tripJson.getString("trainFlightNumber"));
                tripInfo.setSeatInfo(tripJson.getString("seatInfo"));
                BigDecimal tripTicketPrice = tripJson.getBigDecimal("ticketPrice") != null ? tripJson.getBigDecimal("ticketPrice") : BigDecimal.ZERO;
                tripInfo.setReceiptId(tripJson.getString("receiptId"));
                tripInfo.setStatus("0");
                tripInfo.setCreateBy(employeeId);

                com.alibaba.fastjson.JSONArray receipts = tripJson.getJSONArray("receipts");
                if (receipts != null && !receipts.isEmpty())
                {
                    List<String> receiptIds = new ArrayList<>();
                    for (int j = 0; j < receipts.size(); j++)
                    {
                        JSONObject receipt = receipts.getJSONObject(j);
                        if (receipt != null && StringUtils.isNotEmpty(receipt.getString("id")))
                        {
                            receiptIds.add(receipt.getString("id"));
                            BigDecimal amount = receipt.getBigDecimal("totalAmount");
                            if (amount == null)
                            {
                                amount = receipt.getBigDecimal("amount");
                            }
                            if (amount != null)
                            {
                                tripTicketPrice = tripTicketPrice.add(amount);
                            }
                        }
                    }
                    tripInfo.setReceiptIds(com.alibaba.fastjson.JSON.toJSONString(receiptIds));
                    tripInfo.setReceiptCount(receiptIds.size());
                    if (!receiptIds.isEmpty())
                    {
                        tripInfo.setReceiptId(receiptIds.get(0));
                    }
                }
                else if (StringUtils.isNotEmpty(tripJson.getString("receiptId")))
                {
                    tripInfo.setReceiptIds(com.alibaba.fastjson.JSON.toJSONString(java.util.Collections.singletonList(tripJson.getString("receiptId"))));
                    tripInfo.setReceiptCount(1);
                }
                else
                {
                    tripInfo.setReceiptCount(0);
                }
                tripInfo.setTicketPrice(tripTicketPrice);

                // 解析出发时间和到达时间（精确到小时）
                java.text.SimpleDateFormat timeFormat = new java.text.SimpleDateFormat("yyyy-MM-dd HH");
                if (StringUtils.isNotEmpty(tripJson.getString("departureTime")))
                {
                    tripInfo.setDepartureTime(timeFormat.parse(tripJson.getString("departureTime")));
                }
                if (StringUtils.isNotEmpty(tripJson.getString("arrivalTime")))
                {
                    tripInfo.setArrivalTime(timeFormat.parse(tripJson.getString("arrivalTime")));
                }

                tripInfoService.insertCyReimbTripInfo(tripInfo);
                logger.info("保存行程信息成功，ID: {}, 类型: {}", tripInfo.getId(), tripInfo.getTripType());
            }

            logger.info("行程信息保存完成");
        }
        catch (Exception e)
        {
            logger.error("保存行程信息失败", e);
            // 不抛出异常，避免影响主流程
        }
    }

    private void saveLodgingInfo(String applicationId, JSONObject jsonData, String employeeId)
    {
        try
        {
            com.alibaba.fastjson.JSONArray lodgingArray = jsonData.getJSONArray("lodgingInfoList");
            if (lodgingArray == null || lodgingArray.isEmpty())
            {
                logger.info("没有住宿信息需要保存");
                return;
            }

            java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd");
            for (int i = 0; i < lodgingArray.size(); i++)
            {
                JSONObject lodgingJson = lodgingArray.getJSONObject(i);
                CyReimbLodgingInfo lodgingInfo = new CyReimbLodgingInfo();
                lodgingInfo.setId(IdUtils.fastSimpleUUID());
                lodgingInfo.setApplicationId(applicationId);
                lodgingInfo.setLocation(lodgingJson.getString("location"));
                lodgingInfo.setLocationCode(lodgingJson.getString("locationCode"));
                lodgingInfo.setHotelName(lodgingJson.getString("hotelName"));
                lodgingInfo.setStatus("0");
                lodgingInfo.setCreateBy(employeeId);

                if (StringUtils.isNotEmpty(lodgingJson.getString("checkInDate")))
                {
                    lodgingInfo.setCheckInDate(dateFormat.parse(lodgingJson.getString("checkInDate")));
                }
                if (StringUtils.isNotEmpty(lodgingJson.getString("checkOutDate")))
                {
                    lodgingInfo.setCheckOutDate(dateFormat.parse(lodgingJson.getString("checkOutDate")));
                }

                com.alibaba.fastjson.JSONArray receipts = lodgingJson.getJSONArray("receipts");
                if (receipts != null && !receipts.isEmpty())
                {
                    List<String> receiptIds = new ArrayList<>();
                    for (int j = 0; j < receipts.size(); j++)
                    {
                        JSONObject receipt = receipts.getJSONObject(j);
                        if (receipt != null && StringUtils.isNotEmpty(receipt.getString("id")))
                        {
                            receiptIds.add(receipt.getString("id"));
                        }
                    }
                    lodgingInfo.setReceiptIds(com.alibaba.fastjson.JSON.toJSONString(receiptIds));
                    lodgingInfo.setReceiptCount(receiptIds.size());
                }
                else
                {
                    lodgingInfo.setReceiptCount(0);
                }

                lodgingInfoService.insertCyReimbLodgingInfo(lodgingInfo);
            }
        }
        catch (Exception e)
        {
            logger.error("保存住宿信息失败", e);
        }
    }

    private Map<String, String> getTravelCategoryLabelMap()
    {
        List<SysDictData> dictList = dictTypeService.selectDictDataByType(TRAVEL_CATEGORY_DICT_TYPE);
        Map<String, String> categoryLabelMap = new HashMap<>();
        for (SysDictData dict : dictList)
        {
            if (StringUtils.isNotEmpty(dict.getDictValue()) && StringUtils.isNotEmpty(dict.getDictLabel()))
            {
                categoryLabelMap.put(dict.getDictValue(), dict.getDictLabel());
            }
        }
        return categoryLabelMap;
    }

    private String resolveTravelCategoryName(CyCompanyTravelCategory category, Map<String, String> categoryLabelMap)
    {
        String categoryName = categoryLabelMap.get(category.getCategoryCode());
        if (StringUtils.isNotEmpty(categoryName))
        {
            return categoryName;
        }
        return category.getCategoryName();
    }
}
