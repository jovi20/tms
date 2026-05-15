package com.ruoyi.chengyun.service.impl;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.chengyun.domain.BatchSettlement;
import com.ruoyi.chengyun.domain.BatchSettlementDetail;
import com.ruoyi.chengyun.domain.BatchSettlementLog;
import com.ruoyi.chengyun.domain.BatchSettlementSummary;
import com.ruoyi.chengyun.mapper.BatchSettlementMapper;
import com.ruoyi.chengyun.service.IBatchSettlementService;
import com.ruoyi.chengyun.service.ICyReimbProcessLogService;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.uuid.IdUtils;

/**
 * 批次结算中心Service业务层处理
 */
@Service
public class BatchSettlementServiceImpl implements IBatchSettlementService
{
    private static final String STATUS_CREATED = "created";
    private static final String STATUS_APPROVED = "approved";
    private static final String STATUS_PAYING = "paying";
    private static final String STATUS_FINISHED = "finished";
    private static final String STATUS_PAYMENT_RETURNED = "paymentReturned";
    private static final String STATUS_REJECTED = "rejected";

    @Autowired
    private BatchSettlementMapper batchSettlementMapper;

    @Autowired
    private ICyReimbProcessLogService processLogService;

    @Autowired
    private EmailNoticeService emailNoticeService;

    @Override
    public List<BatchSettlementSummary> selectCreateBatchSummaryList(BatchSettlementSummary summary)
    {
        return batchSettlementMapper.selectCreateBatchSummaryList(summary);
    }

    @Override
    public List<BatchSettlementDetail> selectCreateBatchDetailList(BatchSettlementSummary summary)
    {
        return batchSettlementMapper.selectCreateBatchDetailList(summary);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult launch(BatchSettlementSummary params, String operatorId, String operatorName)
    {
        if (params == null || StringUtils.isEmpty(params.getCompanyId()))
        {
            return AjaxResult.error("请选择需要发起结算的公司");
        }

        BatchSettlementSummary summary = batchSettlementMapper.selectCreateBatchSummary(params);
        if (summary == null || summary.getApplicationCount() == null || summary.getApplicationCount() == 0)
        {
            return AjaxResult.error("当前公司没有可发起结算的报销单");
        }

        List<BatchSettlementDetail> details = batchSettlementMapper.selectCreateBatchDetailList(params);
        if (details == null || details.isEmpty())
        {
            return AjaxResult.error("当前公司没有可发起结算的报销单");
        }

        String settlementId = IdUtils.fastSimpleUUID();
        BatchSettlement settlement = new BatchSettlement();
        settlement.setId(settlementId);
        settlement.setSettlementNo(generateSettlementNo());
        settlement.setCompanyId(summary.getCompanyId());
        settlement.setCompanyName(summary.getCompanyName());
        settlement.setApplicationCount(summary.getApplicationCount());
        settlement.setTotalAmount(summary.getTotalAmount());
        settlement.setPayableAmount(summary.getPayableAmount());
        settlement.setTaxRate(summary.getTaxRate());
        settlement.setStatus(STATUS_CREATED);
        settlement.setEmailNoticeStatus("0");
        settlement.setCreateBy(operatorId);
        settlement.setRemark("创建批次结算单");
        batchSettlementMapper.insertBatchSettlement(settlement);

        List<String> applicationIds = new ArrayList<>();
        for (BatchSettlementDetail detail : details)
        {
            detail.setId(IdUtils.fastSimpleUUID());
            detail.setSettlementId(settlementId);
            detail.setReturnStatus("0");
            detail.setPaymentStatus("normal");
            applicationIds.add(detail.getApplicationId());
        }
        batchSettlementMapper.batchInsertBatchSettlementDetail(details);

        int updated = batchSettlementMapper.updateReimbApplicationsToSettlement(settlementId, applicationIds, operatorId);
        if (updated != applicationIds.size())
        {
            throw new RuntimeException("部分报销单状态已变化，请刷新后重试");
        }

        for (BatchSettlementDetail detail : details)
        {
            recordApplicationLog(detail, "settlementLaunch", "approvedC", "settlement", operatorId, operatorName, "business", settlement.getSettlementNo());
        }
        recordBatchLog(settlement, "launch", null, STATUS_CREATED, operatorId, operatorName, "business", "创建批次结算单");

        AjaxResult result = AjaxResult.success("批次结算单发起成功");
        String emailMessage = sendNoticeEmail(settlement);
        if (StringUtils.isNotEmpty(emailMessage))
        {
            result.put("emailMessage", emailMessage);
        }
        result.put("settlementId", settlementId);
        result.put("settlementNo", settlement.getSettlementNo());
        return result;
    }

    @Override
    public BatchSettlement selectBatchSettlementById(String id)
    {
        return batchSettlementMapper.selectBatchSettlementById(id);
    }

    @Override
    public List<BatchSettlement> selectBatchSettlementList(BatchSettlement settlement)
    {
        return batchSettlementMapper.selectBatchSettlementList(settlement);
    }

    @Override
    public List<BatchSettlementDetail> selectBatchSettlementDetailList(BatchSettlementDetail detail)
    {
        return batchSettlementMapper.selectBatchSettlementDetailList(detail);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult audit(String settlementId, String action, String auditRemark, String operatorId, String operatorName)
    {
        BatchSettlement settlement = requireSettlement(settlementId);
        if (!STATUS_CREATED.equals(settlement.getStatus()))
        {
            return AjaxResult.error("当前批次不在待企业审核状态");
        }

        String targetStatus;
        String actionType;
        if ("approved".equals(action))
        {
            targetStatus = STATUS_APPROVED;
            actionType = "auditApproved";
        }
        else if ("rejected".equals(action))
        {
            if (StringUtils.isEmpty(auditRemark))
            {
                return AjaxResult.error("审核拒绝时必须填写意见");
            }
            targetStatus = STATUS_REJECTED;
            actionType = "auditRejected";
        }
        else
        {
            return AjaxResult.error("审核动作不正确");
        }

        BatchSettlement update = new BatchSettlement();
        update.setId(settlementId);
        update.setStatus(targetStatus);
        update.setAuditBy(operatorId);
        update.setAuditName(defaultName(operatorId, operatorName));
        update.setAuditRemark(auditRemark);
        update.setUpdateBy(operatorId);
        batchSettlementMapper.updateBatchSettlement(update);

        if (STATUS_REJECTED.equals(targetStatus))
        {
            batchSettlementMapper.updateReimbApplicationsToApprovedC(settlementId, operatorId);
            for (BatchSettlementDetail detail : loadDetails(settlementId))
            {
                recordApplicationLog(detail, "settlementRejectRollback", "settlement", "approvedC", operatorId, operatorName, "customer", auditRemark);
            }
        }
        recordBatchLog(settlement, actionType, STATUS_CREATED, targetStatus, operatorId, operatorName, "customer", auditRemark);
        return AjaxResult.success("审核处理成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult startPayment(String settlementId, String paymentRemark, String operatorId, String operatorName)
    {
        BatchSettlement settlement = requireSettlement(settlementId);
        if (!STATUS_APPROVED.equals(settlement.getStatus()) && !STATUS_PAYMENT_RETURNED.equals(settlement.getStatus()))
        {
            return AjaxResult.error("当前批次不可发起付款");
        }

        BatchSettlement update = buildPaymentUpdate(settlementId, STATUS_PAYING, paymentRemark, operatorId, operatorName);
        batchSettlementMapper.updateBatchSettlement(update);
        batchSettlementMapper.resetDetailsPaymentStatus(settlementId);
        recordBatchLog(settlement, "paymentStart", settlement.getStatus(), STATUS_PAYING, operatorId, operatorName, "business", paymentRemark);
        return AjaxResult.success("已发起付款");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult finishPayment(String settlementId, String paymentRemark, String operatorId, String operatorName)
    {
        BatchSettlement settlement = requireSettlement(settlementId);
        if (!STATUS_PAYING.equals(settlement.getStatus()))
        {
            return AjaxResult.error("当前批次不在付款中状态");
        }

        BatchSettlement update = buildPaymentUpdate(settlementId, STATUS_FINISHED, paymentRemark, operatorId, operatorName);
        batchSettlementMapper.updateBatchSettlement(update);
        batchSettlementMapper.updateReimbApplicationsToFinished(settlementId, operatorId);
        batchSettlementMapper.updateReceiptUseStatusToReimbursed(settlementId, operatorId);
        for (BatchSettlementDetail detail : loadDetails(settlementId))
        {
            recordApplicationLog(detail, "settlementPaymentFinished", "settlement", "finished", operatorId, operatorName, "business", paymentRemark);
        }
        recordBatchLog(settlement, "paymentFinished", STATUS_PAYING, STATUS_FINISHED, operatorId, operatorName, "business", paymentRemark);
        return AjaxResult.success("付款完成已确认");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult returnPayment(String settlementId, String detailIds, String reason, String operatorId, String operatorName)
    {
        BatchSettlement settlement = requireSettlement(settlementId);
        if (!STATUS_PAYING.equals(settlement.getStatus()))
        {
            return AjaxResult.error("当前批次不在付款中状态");
        }
        if (StringUtils.isEmpty(reason))
        {
            return AjaxResult.error("付款退回原因不能为空");
        }

        List<String> ids = parseIds(detailIds);
        BatchSettlement update = buildPaymentUpdate(settlementId, STATUS_PAYMENT_RETURNED, reason, operatorId, operatorName);
        batchSettlementMapper.updateBatchSettlement(update);
        if (!ids.isEmpty())
        {
            batchSettlementMapper.markDetailsPaymentReturned(settlementId, ids, reason);
        }
        recordBatchLog(settlement, "paymentReturned", STATUS_PAYING, STATUS_PAYMENT_RETURNED, operatorId, operatorName, "business", reason);
        return AjaxResult.success("付款退回已记录");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult returnDetailsToEmployee(String settlementId, String detailIds, String remark, String operatorId, String operatorName)
    {
        BatchSettlement settlement = requireSettlement(settlementId);
        if (!STATUS_REJECTED.equals(settlement.getStatus()) && !STATUS_PAYMENT_RETURNED.equals(settlement.getStatus()))
        {
            return AjaxResult.error("仅失败批次或付款退回批次可退回员工");
        }
        if (StringUtils.isEmpty(remark))
        {
            return AjaxResult.error("退回员工时必须填写意见");
        }
        List<String> ids = parseIds(detailIds);
        if (ids.isEmpty())
        {
            return AjaxResult.error("请选择需要退回员工的报销单");
        }

        batchSettlementMapper.markDetailsReturned(settlementId, ids, operatorId, defaultName(operatorId, operatorName), remark);
        batchSettlementMapper.updateReimbApplicationsToRejectedC(settlementId, ids, operatorId, remark);

        String processType = STATUS_PAYMENT_RETURNED.equals(settlement.getStatus()) ? "settlementPaymentReturnEmployee" : "settlementReturnEmployee";
        String fromStatus = STATUS_PAYMENT_RETURNED.equals(settlement.getStatus()) ? "settlement" : "approvedC";
        for (BatchSettlementDetail detail : loadDetails(settlementId))
        {
            if (ids.contains(detail.getId()))
            {
                recordApplicationLog(detail, processType, fromStatus, "rejectedC", operatorId, operatorName, "business", remark);
            }
        }
        recordBatchLog(settlement, "returnEmployee", settlement.getStatus(), settlement.getStatus(), operatorId, operatorName, "business", remark);
        return AjaxResult.success("已退回员工处理");
    }

    private String sendNoticeEmail(BatchSettlement settlement)
    {
        BatchSettlement emailUpdate = new BatchSettlement();
        emailUpdate.setId(settlement.getId());
        try
        {
            List<String> recipients = batchSettlementMapper.selectNoticeEmailsByCompanyId(settlement.getCompanyId());
            emailNoticeService.sendBatchSettlementNotice(recipients, settlement);
            emailUpdate.setEmailNoticeStatus("1");
            emailUpdate.setEmailNoticeError("");
            batchSettlementMapper.updateSettlementEmailNotice(emailUpdate);
            recordBatchLog(settlement, "emailNotice", STATUS_CREATED, STATUS_CREATED, settlement.getCreateBy(), settlement.getCreateBy(), "system", "邮件通知发送成功");
            return "";
        }
        catch (Exception e)
        {
            String error = e.getMessage();
            if (StringUtils.isNotEmpty(error) && error.length() > 480)
            {
                error = error.substring(0, 480);
            }
            emailUpdate.setEmailNoticeStatus("2");
            emailUpdate.setEmailNoticeError(error);
            batchSettlementMapper.updateSettlementEmailNotice(emailUpdate);
            recordBatchLog(settlement, "emailNoticeFailed", STATUS_CREATED, STATUS_CREATED, settlement.getCreateBy(), settlement.getCreateBy(), "system", error);
            return "邮件通知失败：" + error;
        }
    }

    private BatchSettlement requireSettlement(String settlementId)
    {
        if (StringUtils.isEmpty(settlementId))
        {
            throw new IllegalArgumentException("结算单ID不能为空");
        }
        BatchSettlement settlement = batchSettlementMapper.selectBatchSettlementById(settlementId);
        if (settlement == null)
        {
            throw new IllegalArgumentException("结算单不存在");
        }
        return settlement;
    }

    private BatchSettlement buildPaymentUpdate(String settlementId, String status, String remark, String operatorId, String operatorName)
    {
        BatchSettlement update = new BatchSettlement();
        update.setId(settlementId);
        update.setStatus(status);
        update.setPaymentBy(operatorId);
        update.setPaymentName(defaultName(operatorId, operatorName));
        update.setPaymentRemark(remark);
        update.setUpdateBy(operatorId);
        return update;
    }

    private String generateSettlementNo()
    {
        String prefix = "CY-JSD" + new SimpleDateFormat("yyyyMMdd").format(new Date());
        int next = batchSettlementMapper.countTodaySettlements(prefix) + 1;
        String settlementNo;
        do
        {
            settlementNo = prefix + String.format("%08d", next++);
        }
        while (batchSettlementMapper.selectBatchSettlementByNo(settlementNo) != null);
        return settlementNo;
    }

    private List<BatchSettlementDetail> loadDetails(String settlementId)
    {
        BatchSettlementDetail query = new BatchSettlementDetail();
        query.setSettlementId(settlementId);
        return batchSettlementMapper.selectBatchSettlementDetailList(query);
    }

    private List<String> parseIds(String ids)
    {
        Set<String> result = new LinkedHashSet<>();
        if (StringUtils.isNotEmpty(ids))
        {
            String[] array = ids.split(",");
            for (String id : array)
            {
                if (StringUtils.isNotEmpty(id) && StringUtils.isNotEmpty(id.trim()))
                {
                    result.add(id.trim());
                }
            }
        }
        return new ArrayList<>(result);
    }

    private void recordApplicationLog(BatchSettlementDetail detail, String processType, String fromStatus, String toStatus,
                                      String operatorId, String operatorName, String operatorRole, String remark)
    {
        processLogService.recordProcessLog(detail.getApplicationId(), detail.getApplicationNo(), processType, fromStatus, toStatus,
                operatorId, defaultName(operatorId, operatorName), operatorRole, remark);
    }

    private void recordBatchLog(BatchSettlement settlement, String actionType, String fromStatus, String toStatus,
                                String operatorId, String operatorName, String operatorRole, String remark)
    {
        BatchSettlementLog log = new BatchSettlementLog();
        log.setId(IdUtils.fastSimpleUUID());
        log.setSettlementId(settlement.getId());
        log.setSettlementNo(settlement.getSettlementNo());
        log.setActionType(actionType);
        log.setFromStatus(fromStatus);
        log.setToStatus(toStatus);
        log.setOperatorId(operatorId);
        log.setOperatorName(defaultName(operatorId, operatorName));
        log.setOperatorRole(operatorRole);
        log.setRemark(remark);
        batchSettlementMapper.insertBatchSettlementLog(log);
    }

    private String defaultName(String operatorId, String operatorName)
    {
        return StringUtils.isEmpty(operatorName) ? operatorId : operatorName;
    }
}
