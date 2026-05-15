package com.ruoyi.chengyun.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.chengyun.domain.BatchSettlement;
import com.ruoyi.chengyun.domain.BatchSettlementDetail;
import com.ruoyi.chengyun.domain.BatchSettlementLog;
import com.ruoyi.chengyun.domain.BatchSettlementSummary;

public interface BatchSettlementMapper
{
    public List<BatchSettlementSummary> selectCreateBatchSummaryList(BatchSettlementSummary summary);

    public BatchSettlementSummary selectCreateBatchSummary(BatchSettlementSummary summary);

    public List<BatchSettlementDetail> selectCreateBatchDetailList(BatchSettlementSummary summary);

    public int insertBatchSettlement(BatchSettlement settlement);

    public int batchInsertBatchSettlementDetail(@Param("list") List<BatchSettlementDetail> list);

    public int updateReimbApplicationsToSettlement(@Param("settlementId") String settlementId,
                                                   @Param("applicationIds") List<String> applicationIds,
                                                   @Param("updateBy") String updateBy);

    public int countTodaySettlements(@Param("prefix") String prefix);

    public BatchSettlement selectBatchSettlementById(String id);

    public BatchSettlement selectBatchSettlementByNo(String settlementNo);

    public List<BatchSettlement> selectBatchSettlementList(BatchSettlement settlement);

    public List<BatchSettlementDetail> selectBatchSettlementDetailList(BatchSettlementDetail detail);

    public int updateBatchSettlement(BatchSettlement settlement);

    public int updateSettlementEmailNotice(BatchSettlement settlement);

    public int updateReimbApplicationsToApprovedC(@Param("settlementId") String settlementId,
                                                  @Param("updateBy") String updateBy);

    public int updateReimbApplicationsToRejectedC(@Param("settlementId") String settlementId,
                                                  @Param("detailIds") List<String> detailIds,
                                                  @Param("updateBy") String updateBy,
                                                  @Param("remark") String remark);

    public int updateReimbApplicationsToFinished(@Param("settlementId") String settlementId,
                                                 @Param("updateBy") String updateBy);

    public int updateReceiptUseStatusToReimbursed(@Param("settlementId") String settlementId,
                                                  @Param("updateBy") String updateBy);

    public int markDetailsReturned(@Param("settlementId") String settlementId,
                                   @Param("detailIds") List<String> detailIds,
                                   @Param("returnBy") String returnBy,
                                   @Param("returnName") String returnName,
                                   @Param("returnRemark") String returnRemark);

    public int markDetailsPaymentReturned(@Param("settlementId") String settlementId,
                                          @Param("detailIds") List<String> detailIds,
                                          @Param("paymentReturnReason") String paymentReturnReason);

    public int resetDetailsPaymentStatus(@Param("settlementId") String settlementId);

    public List<String> selectNoticeEmailsByCompanyId(String companyId);

    public int insertBatchSettlementLog(BatchSettlementLog log);
}
