package com.ruoyi.common.utils;

import com.alibaba.fastjson.JSONObject;
import com.baiwang.bop.client.BopException;
import com.baiwang.bop.client.IBopClient;
import com.baiwang.bop.client.impl.BopRestClient;
import com.baiwang.bop.request.impl.isp.impl.OcrStandTicketsRequest;
import com.baiwang.bop.request.impl.isp.node.OcrStandInvoiceDetail;
import com.baiwang.bop.respose.entity.isp.OcrStandTicketsResponse;
import com.baiwang.bop.respose.entity.isp.node.OcrStandTickets;
import com.baiwang.open.client.BWRestClient;
import com.baiwang.open.client.IBWClient;
import com.baiwang.open.entity.request.InputComplianceValidateRequest;
import com.baiwang.open.entity.response.InputComplianceValidateResponse;
import com.baiwang.open.entity.response.node.InputComplianceValidateFullInvoiceInfo;
import com.baiwang.open.exception.BWOpenException;
import com.ruoyi.common.config.BaiwangConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 百望云服务类
 * 
 * @author ruoyi
 */
@Component
public class BaiwangService
{
    private static final Logger log = LoggerFactory.getLogger(BaiwangService.class);
    
    @Autowired
    private BaiwangConfig baiwangConfig;
    
    @Autowired
    private BaiwangAuthService baiwangAuthService;
    
    /**
     * 发票识别(OCR)
     * 
     * @param imageUrl 发票图片URL
     * @return 识别结果
     */
    public Map<String, Object> recognizeInvoice(String imageUrl)
    {
        try
        {
            log.info("开始调用百望云发票识别接口, 图片URL: {}", imageUrl);
            
            // 获取有效Token
            String token = baiwangAuthService.getValidToken();
            
            // 创建OCR请求
            OcrStandTicketsRequest request = new OcrStandTicketsRequest();
            request.setFileUrl(imageUrl);  // 使用URL方式
            request.setServiceMode("0");   // 0-同步
            request.setServiceMold("1");   // 1-全票种
            
            // 创建客户端并执行请求
            IBopClient client = new BopRestClient(
                baiwangConfig.getBaseUrl(), 
                baiwangConfig.getAppKey(), 
                baiwangConfig.getAppSecret()
            );
            
            OcrStandTicketsResponse response = client.execute(request, token, OcrStandTicketsResponse.class);
            
            log.info("百望云OCR响应: {}", response);
            
            // 检查响应是否成功
            if (response != null)
            {
                // 解析OCR结果
                return parseOcrResult(response.getResponse().get(0));
            }
            else
            {
                throw new RuntimeException("发票识别失败: " );
            }
        }
        catch (BopException e)
        {
            log.error("百望云API调用异常");
            log.error("RequestId: {}", e.getRequestId());
            log.error("ErrCode: {}", e.getErrCode());
            log.error("ErrMsg: {}", e.getErrMsg());
            log.error("SubCode: {}", e.getSubCode());
            log.error("SubMessage: {}", e.getSubMessage());
            throw new RuntimeException("发票识别异常: " + e.getSubMessage());
        }
        catch (Exception e)
        {
            log.error("调用百望云发票识别接口异常", e);
            throw new RuntimeException("发票识别异常: " + e.getMessage());
        }
    }
    

    
    /**
     * 解析OCR识别结果
     * 
     * @param response OCR响应对象
     * @return 标准化后的发票信息
     */
    private Map<String, Object> parseOcrResult(OcrStandTickets response)
    {
        Map<String, Object> result = new HashMap<>();
        
        // 基础发票信息
        String invoiceType = response.getInvoiceType();
        result.put("receiptType", mapInvoiceType(invoiceType));  // 票据类型映射
        result.put("receiptCategory", invoiceType);               // 原始发票类型
        
        // 根据发票项目自动识别票据行业
        result.put("receiptIndustry", detectReceiptIndustry(response));
        result.put("invoiceCode", response.getInvoiceCode());     // 发票代码
        result.put("invoiceNumber", response.getInvoiceNo());     // 发票号码
        result.put("invoiceDate", response.getInvoiceDate());     // 开票日期
        
        // 金额相关
        result.put("amount", response.getTotalAmount());          // 不含税金额
        result.put("taxAmount", response.getTotalTax());          // 合计税额
        result.put("totalAmount", response.getAmountTax());       // 价税合计
        if (response.getOtherTax() != null) {
            result.put("otherTax", response.getOtherTax());       // 其他税费
        }
        
        // 交易方信息
        result.put("sellerName", response.getSaleName());         // 销售方名称
        result.put("buyerName", response.getPurchaserName());     // 购买方名称
        
        // 可选字段 - 税号
        if (response.getCheckCode() != null) {
            result.put("checkCode", response.getCheckCode());     // 校验码
        }
        if (response.getPurchaserTaxNo() != null) {
            result.put("purchaserTaxNo", response.getPurchaserTaxNo());  // 购方税号
        }
        if (response.getSaleTaxNo() != null) {
            result.put("saleTaxNo", response.getSaleTaxNo());     // 销方税号
        }
        
        // 交通票据专属字段
        if (response.getDrawer() != null) {
            result.put("drawer", response.getDrawer());           // 开票人/乘车人/乘机人
        }
        if (response.getLeaveCity() != null) {
            result.put("leaveCity", response.getLeaveCity());     // 出发城市/站
        }
        if (response.getArriveCity() != null) {
            result.put("arriveCity", response.getArriveCity());   // 到达城市/站
        }
        if (response.getTrainNumber() != null) {
            result.put("trainNumber", response.getTrainNumber()); // 车次号/航班号
        }
        if (response.getIdNum() != null) {
            result.put("idNum", response.getIdNum());             // 身份证号
        }
        if (response.getTrainSeat() != null) {
            result.put("trainSeat", response.getTrainSeat());     // 座位/座舱等级
        }
        if (response.getLeaveTime() != null) {
            result.put("leaveTime", response.getLeaveTime());     // 出发时间
        }
        if (response.getArriveTime() != null) {
            result.put("arriveTime", response.getArriveTime());   // 到达时间
        }
        
        // 机动车/出租车专属字段
        if (response.getCarNo() != null) {
            result.put("carNo", response.getCarNo());             // 车牌号
        }
        if (response.getFuelSurcharge() != null) {
            result.put("fuelSurcharge", response.getFuelSurcharge()); // 燃油附加费
        }
        if (response.getCivilAviationFund() != null) {
            result.put("civilAviationFund", response.getCivilAviationFund()); // 民航发展基金
        }
        
        // 地址电话信息
        if (response.getSellerAddrTel() != null) {
            result.put("sellerAddrTel", response.getSellerAddrTel());     // 销方地址电话
        }
        if (response.getSellerBankAccount() != null) {
            result.put("sellerBankAccount", response.getSellerBankAccount()); // 销方开户行及账号
        }
        if (response.getBuyerAddrTel() != null) {
            result.put("buyerAddrTel", response.getBuyerAddrTel());       // 购方地址电话
        }
        if (response.getBuyerBankAccount() != null) {
            result.put("buyerBankAccount", response.getBuyerBankAccount()); // 购方开户行及账号
        }
        
        // 其他重要字段
        if (response.getRemark() != null) {
            result.put("remark", response.getRemark());           // 备注
        }
        if (response.getMachineCode() != null) {
            result.put("machineCode", response.getMachineCode()); // 机器编号
        }
        if (response.getInvoiceTemplateType() != null) {
            result.put("invoiceTemplateType", response.getInvoiceTemplateType()); // 发票联次
        }
        if (response.getTitle() != null) {
            result.put("title", response.getTitle());             // 票据标题
        }
        if (response.getKind() != null) {
            result.put("kind", response.getKind());               // 发票消费类型（餐饮/交通/住宿等）
        }
        
        // 增值税发票明细（detailList）
        if (response.getDetailList() != null && !response.getDetailList().isEmpty()) {
            // 将明细列表转换为JSON字符串存储
            String detailListJson = JSONObject.toJSONString(response.getDetailList());
            result.put("detailList", detailListJson);
            result.put("detailCount", response.getDetailList().size()); // 明细行数
        }
        
        return result;
    }
    
    /**
     * 映射发票类型到系统字典
     * 
     * @param baiwangType 百望云发票类型代码
     * @return 系统字典值
     */
    private String mapInvoiceType(String baiwangType)
    {
        if (baiwangType == null) {
            return "999";
        }
        
        switch (baiwangType) {
            // 增值税发票类
            case "100": return "1";  // 增值税专用发票
            case "101": return "2";  // 增值税普通发票
            case "102": return "3";  // 增值税电子普通发票
            case "103": return "4";  // 增值税电子专用发票
            case "107": return "1";  // 电子发票（增值税专用发票）
            case "108": return "2";  // 电子发票（普通发票）
            
            // 数电票类
            case "109": return "8";  // 数电票（机动车销售统一发票）
            case "110": return "9";  // 数电票（二手车销售统一发票）
            case "111": return "8";  // 数电纸质发票（机动车销售统一发票）
            case "112": return "9";  // 数电纸质发票（二手车销售统一发票）
            case "113": return "1";  // 增值税发票清单
            
            // 机动车/二手车
            case "200": return "8";  // 机动车销售统一发票
            case "201": return "9";  // 二手车销售统一发票
            
            // 其他发票
            case "300": return "2";  // 增值税普通发票（卷票）
            case "305": return "10"; // 定额发票
            case "306": return "11"; // 机打发票
            case "309": return "12"; // 区块链电子发票
            case "312": return "11"; // 机打电子发票
            
            // 交通票据类
            case "301": return "5";  // 火车票
            case "313": return "5";  // 数电票（铁路电子客票）
            case "315": return "5";  // 数电票（铁路电子客票）退改费
            case "311": return "5";  // 火车票退票费
            
            case "302": return "6";  // 飞机票（电子客票行程单）
            case "314": return "6";  // 数电票（航空运输电子客票行程单）
            case "316": return "6";  // 数电票（航空运输电子客票行程单）退改费
            case "317": return "6";  // 机票退改费
            
            case "303": return "7";  // 出租车
            case "304": return "13"; // 客运汽车
            case "308": return "14"; // 客运船票
            case "310": return "15"; // 滴滴行程单
            
            case "307": return "16"; // 过路费发票
            
            // 医疗票据
            case "401": return "17"; // 医疗电子票据（门诊）
            case "402": return "18"; // 医疗电子票据（住院）
            
            // 税务票据
            case "400": return "19"; // 非税收入类票据
            case "500": return "20"; // 完税证明（或税收缴款书）
            case "600": return "21"; // 海关缴款书
            
            // 其他
            case "998": return "998"; // 非发票
            default: return "999";    // 其他发票
        }
    }
    
    /**
     * 根据发票项目自动识别票据行业
     * 
     * @param response OCR响应对象
     * @return 票据行业（1住宿 3交通 2其他）
     */
    private String detectReceiptIndustry(OcrStandTickets response) {
        // 首先判断是否为火车票类型（receiptType=5）或机票类型（receiptType=6）
        String invoiceType = response.getInvoiceType();
        if ("301".equals(invoiceType) || "313".equals(invoiceType) || "315".equals(invoiceType) || "311".equals(invoiceType)) {
            return "3"; // 火车票 - 交通
        }
        if ("302".equals(invoiceType) || "314".equals(invoiceType) || "316".equals(invoiceType) || "317".equals(invoiceType)) {
            return "3"; // 机票 - 交通
        }
            
        // 优先从 kind 字段判断（发票消费类型）
        if (response.getKind() != null) {
            String kind = response.getKind().trim();
            // 如果kind包含"住宿"等关键词，判定为住宿行业
            if (kind.contains("住宿") || kind.contains("酒店") || kind.contains("旅馆")) {
                return "1"; // 住宿
            }
            // 如果kind包含交通相关关键词
            if (kind.contains("交通") || kind.contains("运输") || kind.contains("客运")) {
                return "3"; // 交通
            }
        }
            
        // 从销方名称判断
        if (response.getSaleName() != null) {
            String sellerName = response.getSaleName().trim();
            // 如果销方名称包含住宿相关关键词
            if (sellerName.contains("酒店") || sellerName.contains("宾馆") || 
                sellerName.contains("旅馆") || sellerName.contains("饭店") ||
                sellerName.contains("客栈") || sellerName.contains("度假村")) {
                return "1"; // 住宿
            }
            // 如果销方名称包含交通相关关键词
            if (sellerName.contains("铁路") || sellerName.contains("火车") || 
                sellerName.contains("客运") || sellerName.contains("交通")) {
                return "3"; // 交通
            }
        }
            
        // 从备注信息判断
        if (response.getRemark() != null) {
            String remark = response.getRemark().trim();
            if (remark.contains("住宿") || remark.contains("房费") || 
                remark.contains("酒店") || remark.contains("客房")) {
                return "1"; // 住宿
            }
            if (remark.contains("火车") || remark.contains("铁路") || 
                remark.contains("交通") || remark.contains("客运")) {
                return "3"; // 交通
            }
        }
            
        // 从发票明细判断（如果有）
        if (response.getDetailList() != null && !response.getDetailList().isEmpty()) {
            for (OcrStandInvoiceDetail item : response.getDetailList()) {
                String itemName = "";
                if (item.getCommodityName() != null) {
                    itemName = item.getCommodityName();
                }
                if (itemName.contains("住宿") || itemName.contains("房费") || 
                    itemName.contains("酒店") || itemName.contains("客房")) {
                    return "1"; // 住宿
                }
                if (itemName.contains("火车") || itemName.contains("铁路") || 
                    itemName.contains("交通") || itemName.contains("客运")) {
                    return "3"; // 交通
                }
            }
        }
            
        // 默认为其他
        return "2";
    }
    
    /**
     * 增值税发票验真
     * 
     * @param invoiceCode 发票代码
     * @param invoiceNumber 发票号码
     * @param billingDate 开票日期(yyyy-MM-dd)
     * @param totalAmount 价税合计
     * @param checkCode 校验码(6位或20位)
     * @param taxNo 购方税号
     * @param invoiceType 发票类型(01-增值税专用发票, 04-增值税普通发票, 08-增值税电子普通发票等)
     * @param electricType 电票类型(102-增值税电子普通发票, 103-增值税电子专用发票等)
     * @return 验真结果
     */
    public Map<String, Object> validateInvoice(
        String invoiceCode,
        String invoiceNumber,
        String billingDate,
        String totalAmount,
        String checkCode,
        String taxNo,
        String invoiceType,
        String electricType)
    {
        try
        {
            log.info("开始调用百望云发票验真接口, 发票号码: {}", invoiceNumber);
            
            // 获取有效Token
            String token = baiwangAuthService.getValidToken();
            
            // 创建验真请求
            InputComplianceValidateRequest request = new InputComplianceValidateRequest();
            request.setInvoiceCode(invoiceCode);           // 发票代码
            request.setInvoiceNumber(invoiceNumber);       // 发票号码
            request.setBillingDate(billingDate);           // 开票日期
            request.setTotalAmount(totalAmount);           // 价税合计
            request.setCheckCode_6(checkCode);             // 校验码
            request.setTaxNo(taxNo);                       // 购方税号
            request.setInvoiceType(invoiceType);           // 发票类型
            if (electricType != null) {
                request.setElectricType(electricType);     // 电票类型
            }
            
            // 创建客户端并执行请求
            IBWClient client = new BWRestClient(
                baiwangConfig.getBaseUrl(),
                baiwangConfig.getAppKey(),
                baiwangConfig.getAppSecret()
            );
            
            InputComplianceValidateResponse response = client.inputCompliance().validate(request, token);
            
            log.info("百望云发票验真响应: {}", response);
            
            // 解析验真结果
            return parseValidateResult(response);
        }
        catch (BWOpenException e)
        {
            log.error("百望云发票验真API调用异常");
            log.error("Code: {}", e.getCode());
            log.error("Message: {}", e.getMessage());
            log.error("SubCode: {}", e.getSubCode());
            log.error("SubMessage: {}", e.getSubMessage());
            throw new RuntimeException("发票验真异常: " + e.getSubMessage());
        }
        catch (Exception e)
        {
            log.error("调用百望云发票验真接口异常", e);
            throw new RuntimeException("发票验真异常: " + e.getMessage());
        }
    }
    
    /**
     * 解析发票验真结果
     * 
     * @param response 验真响应对象
     * @return 标准化后的验真结果
     */
    private Map<String, Object> parseValidateResult(InputComplianceValidateResponse response) {
        Map<String, Object> result = new HashMap<>();

        if (response == null) {
            result.put("success", false);
            result.put("message", "验真响应为空");
            return result;
        }

        // 判断发票是否为真：根据 data 是否有值
        boolean hasData = response.getResponse() != null && response.getResponse().getData() != null;
        result.put("success", hasData);
        
        // 如果没有数据，说明发票为假或不存在
        if (!hasData) {
            result.put("message", "发票验证失败：未查询到发票信息");
            return result;
        }

        // 验真详细信息 - 从 response.data 中获取
        InputComplianceValidateFullInvoiceInfo data = response.getResponse().getData();

        // 发票状态和类型
        result.put("invoiceStatus", data.getState());                    // 发票状态(0-正常)
        result.put("invoiceType", response.getResponse().getInvoiceType()); // 发票类型

        // 发票基本信息
        result.put("invoiceCode", data.getInvoiceCode());               // 发票代码
        result.put("invoiceNumber", data.getInvoiceNumber());           // 发票号码
        result.put("billingDate", data.getBillingDate());               // 开票日期
        result.put("billingTime", data.getBillingTime());               // 开票时间

        // 金额信息
        result.put("totalAmount", data.getTotalAmount());               // 不含税金额
        result.put("tax", data.getTax());                               // 税额
        result.put("amountTax", data.getAmountTax());                   // 价税合计
        result.put("otherTax", data.getOtherTax());                     // 其他税费
        result.put("totalAmountCN", data.getTotalAmountCN());           // 价税合计大写

        // 销售方信息
        result.put("sellerName", data.getSalesName());                  // 销方名称
        result.put("sellerTaxNo", data.getSalesTaxNo());                // 销方税号
        result.put("sellerAddress", data.getSalesAddress());            // 销方地址
        result.put("sellerPhone", data.getSalesPhone());                // 销方电话
        result.put("sellerBank", data.getSalesBank());                  // 销方开户行
        result.put("sellerBankNo", data.getSalesBankNo());              // 销方账号

        // 购买方信息
        result.put("buyerName", data.getPurchaserName());               // 购方名称
        result.put("buyerTaxNo", data.getPurchaserTaxNo());             // 购方税号
        result.put("buyerAddress", data.getPurchaserAddress());         // 购方地址
        result.put("buyerPhone", data.getPurchaserPhone());             // 购方电话
        result.put("buyerBank", data.getPurchaserBank());               // 购方开户行

        // 校验信息
        result.put("checkCode", data.getCheckCode());                   // 校验码
        result.put("machineCode", data.getMachineCode());               // 机器编号
        result.put("taxControlCode", data.getTaxControlCode());         // 税控码

        // 税务信息
        result.put("taxRate", data.getTaxRate());                       // 税率
        result.put("taxAuthorityName", data.getTaxAuthorityName());     // 主管税务机关名称
        result.put("taxAuthorityNo", data.getTaxAuthorityNo());         // 主管税务机关代码

        // 备注和其他
        result.put("remarks", data.getRemarks());                       // 备注
        result.put("payee", data.getPayee());                           // 收款人
        result.put("checker", data.getChecker());                       // 复核人
        result.put("drawer", data.getDrawer());                         // 开票人

        // 特殊标记
        result.put("oilMark", data.getOilMark());                       // 成品油标记
        result.put("specialTicketMark", data.getSpecialTicketMark());   // 专用发票标记
        result.put("invTaxSign", data.getInvTaxSign());                 // 发票税收标记

        // 发票明细列表
        if (data.getInvoiceList() != null && !data.getInvoiceList().isEmpty()) {
            result.put("detailList", JSONObject.toJSONString(data.getInvoiceList()));
            result.put("detailCount", data.getInvoiceList().size());
        }

        return result;
    }
}
