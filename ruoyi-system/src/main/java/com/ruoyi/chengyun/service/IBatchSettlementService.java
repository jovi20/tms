package com.ruoyi.chengyun.service;

import java.util.List;
import com.ruoyi.chengyun.domain.BatchSettlement;
import com.ruoyi.chengyun.domain.BatchSettlementDetail;
import com.ruoyi.chengyun.domain.BatchSettlementSummary;
import com.ruoyi.common.core.domain.AjaxResult;

/**
 * 批次结算中心Service接口
 */
public interface IBatchSettlementService
{
    public List<BatchSettlementSummary> selectCreateBatchSummaryList(BatchSettlementSummary summary);

    public List<BatchSettlementDetail> selectCreateBatchDetailList(BatchSettlementSummary summary);

    public AjaxResult launch(BatchSettlementSummary params, String operatorId, String operatorName);

    public BatchSettlement selectBatchSettlementById(String id);

    public List<BatchSettlement> selectBatchSettlementList(BatchSettlement settlement);

    public List<BatchSettlementDetail> selectBatchSettlementDetailList(BatchSettlementDetail detail);

    public AjaxResult audit(String settlementId, String action, String auditRemark, String operatorId, String operatorName);

    public AjaxResult startPayment(String settlementId, String paymentRemark, String operatorId, String operatorName);

    public AjaxResult finishPayment(String settlementId, String paymentRemark, String operatorId, String operatorName);

    public AjaxResult returnPayment(String settlementId, String detailIds, String reason, String operatorId, String operatorName);

    public AjaxResult returnDetailsToEmployee(String settlementId, String detailIds, String remark, String operatorId, String operatorName);
}
