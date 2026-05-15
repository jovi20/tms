package com.ruoyi.chengyun.service.impl;

import java.util.List;
import java.util.Date;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.alibaba.fastjson.JSONObject;
import com.ruoyi.chengyun.mapper.CyReimbApplicationMapper;
import com.ruoyi.chengyun.mapper.CyReimbCategoryDetailMapper;
import com.ruoyi.chengyun.mapper.CyReceiptInfoMapper;
import com.ruoyi.chengyun.domain.CyReimbApplication;
import com.ruoyi.chengyun.domain.CyReimbCategoryDetail;
import com.ruoyi.chengyun.domain.CyReceiptInfo;
import com.ruoyi.chengyun.domain.CyMemberInfoBasic;
import com.ruoyi.chengyun.domain.CyCompanyInfoBasic;
import com.ruoyi.chengyun.domain.CyCompanyTravelCategory;
import com.ruoyi.chengyun.service.ICyReimbApplicationService;
import com.ruoyi.chengyun.service.ICyReimbProcessLogService;
import com.ruoyi.chengyun.service.ICyMemberInfoBasicService;
import com.ruoyi.chengyun.service.ICyCompanyInfoBasicService;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.common.core.domain.AjaxResult;

/**
 * 报销申请Service业务层处理
 *
 * @author ruoyi
 */
@Service
public class CyReimbApplicationServiceImpl implements ICyReimbApplicationService
{
    @Autowired
    private CyReimbApplicationMapper cyReimbApplicationMapper;

    @Autowired
    private CyReimbCategoryDetailMapper reimbCategoryDetailMapper;

    @Autowired
    private CyReceiptInfoMapper receiptInfoMapper;

    @Autowired
    private ICyReimbProcessLogService processLogService;

    @Autowired
    private ICyMemberInfoBasicService memberInfoService;

    @Autowired
    private ICyCompanyInfoBasicService companyInfoService;

    /**
     * 查询报销申请
     *
     * @param id 报销申请主键
     * @return 报销申请
     */
    @Override
    public CyReimbApplication selectCyReimbApplicationById(String id)
    {
        return cyReimbApplicationMapper.selectCyReimbApplicationById(id);
    }

    /**
     * 查询报销申请列表
     *
     * @param cyReimbApplication 报销申请
     * @return 报销申请
     */
    @Override
    public List<CyReimbApplication> selectCyReimbApplicationList(CyReimbApplication cyReimbApplication)
    {
        return cyReimbApplicationMapper.selectCyReimbApplicationList(cyReimbApplication);
    }

    /**
     * 新增报销申请
     *
     * @param cyReimbApplication 报销申请
     * @return 结果
     */
    @Override
    public int insertCyReimbApplication(CyReimbApplication cyReimbApplication)
    {
        return cyReimbApplicationMapper.insertCyReimbApplication(cyReimbApplication);
    }

    /**
     * 修改报销申请
     *
     * @param cyReimbApplication 报销申请
     * @return 结果
     */
    @Override
    public int updateCyReimbApplication(CyReimbApplication cyReimbApplication)
    {
        return cyReimbApplicationMapper.updateCyReimbApplication(cyReimbApplication);
    }

    /**
     * 批量删除报销申请
     *
     * @param ids 需要删除的报销申请主键
     * @return 结果
     */
    @Override
    public int deleteCyReimbApplicationByIds(String[] ids)
    {
        return cyReimbApplicationMapper.deleteCyReimbApplicationByIds(ids);
    }

    /**
     * 删除报销申请信息
     *
     * @param id 报销申请主键
     * @return 结果
     */
    @Override
    public int deleteCyReimbApplicationById(String id)
    {
        return cyReimbApplicationMapper.deleteCyReimbApplicationById(id);
    }

    /**
     * 审核报销申请
     *
     * @param id 报销申请ID
     * @param status 审核状态：approvedB-业务员通过，rejectedB-业务员拒绝
     * @param approveRemark 审批意见
     * @param approverId 审批人ID
     * @return 结果
     */
    @Override
    public int approveReimbApplication(String id, String status, String approveRemark, String approverId)
    {
        // 查询当前申请信息，获取旧状态和申请单号
        CyReimbApplication oldApplication = cyReimbApplicationMapper.selectCyReimbApplicationById(id);
        if (oldApplication == null)
        {
            return 0;
        }

        String fromStatus = oldApplication.getStatus();
        String applicationNo = oldApplication.getApplicationNo();

        // 更新申请状态
        CyReimbApplication application = new CyReimbApplication();
        application.setId(id);
        application.setStatus(status);
        application.setApproveTime(new Date());
        application.setApproverId(approverId);
        application.setApproveRemark(approveRemark);

        int result = cyReimbApplicationMapper.updateCyReimbApplication(application);

        // 记录流程日志
        if (result > 0)
        {
            String processType = "approve";
            String operatorRole = ("approvedC".equals(status) || "rejectedC".equals(status)) ? "customer" : "business";

            processLogService.recordProcessLog(
                    id,
                    applicationNo,
                    processType,
                    fromStatus,
                    status,
                    approverId,
                    approverId, // operatorName暂时使用approverId
                    operatorRole,
                    approveRemark
            );
        }

        // 如果最终完成，更新票据状态为“已报销”
        if ("finished".equals(status))
        {
            // TODO: 这里需要更新关联票据的使用状态为“2”（已报销）
            // 可以调用票据服务的更新方法
        }

        return result;
    }
}
