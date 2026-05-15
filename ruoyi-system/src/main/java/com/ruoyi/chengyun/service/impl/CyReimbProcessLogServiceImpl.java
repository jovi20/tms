package com.ruoyi.chengyun.service.impl;

import java.util.Date;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.chengyun.mapper.CyReimbProcessLogMapper;
import com.ruoyi.chengyun.domain.CyReimbProcessLog;
import com.ruoyi.chengyun.service.ICyReimbProcessLogService;

/**
 * 报销申请流程记录Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-04-28
 */
@Service
public class CyReimbProcessLogServiceImpl implements ICyReimbProcessLogService 
{
    @Autowired
    private CyReimbProcessLogMapper cyReimbProcessLogMapper;

    /**
     * 查询报销申请流程记录
     * 
     * @param id 报销申请流程记录主键
     * @return 报销申请流程记录
     */
    @Override
    public CyReimbProcessLog selectCyReimbProcessLogById(String id)
    {
        return cyReimbProcessLogMapper.selectCyReimbProcessLogById(id);
    }

    /**
     * 查询报销申请流程记录列表
     * 
     * @param cyReimbProcessLog 报销申请流程记录
     * @return 报销申请流程记录
     */
    @Override
    public List<CyReimbProcessLog> selectCyReimbProcessLogList(CyReimbProcessLog cyReimbProcessLog)
    {
        return cyReimbProcessLogMapper.selectCyReimbProcessLogList(cyReimbProcessLog);
    }

    /**
     * 根据申请ID查询流程记录列表
     * 
     * @param applicationId 申请ID
     * @return 流程记录集合
     */
    @Override
    public List<CyReimbProcessLog> selectCyReimbProcessLogByApplicationId(String applicationId)
    {
        return cyReimbProcessLogMapper.selectCyReimbProcessLogByApplicationId(applicationId);
    }

    /**
     * 新增报销申请流程记录
     * 
     * @param cyReimbProcessLog 报销申请流程记录
     * @return 结果
     */
    @Override
    public int insertCyReimbProcessLog(CyReimbProcessLog cyReimbProcessLog)
    {
        cyReimbProcessLog.setId(UUID.randomUUID().toString().replace("-", ""));
        cyReimbProcessLog.setCreateTime(new Date());
        return cyReimbProcessLogMapper.insertCyReimbProcessLog(cyReimbProcessLog);
    }

    /**
     * 修改报销申请流程记录
     * 
     * @param cyReimbProcessLog 报销申请流程记录
     * @return 结果
     */
    @Override
    public int updateCyReimbProcessLog(CyReimbProcessLog cyReimbProcessLog)
    {
        return cyReimbProcessLogMapper.updateCyReimbProcessLog(cyReimbProcessLog);
    }

    /**
     * 批量删除报销申请流程记录
     * 
     * @param ids 需要删除的报销申请流程记录主键
     * @return 结果
     */
    @Override
    public int deleteCyReimbProcessLogByIds(String[] ids)
    {
        return cyReimbProcessLogMapper.deleteCyReimbProcessLogByIds(ids);
    }

    /**
     * 删除报销申请流程记录信息
     * 
     * @param id 报销申请流程记录主键
     * @return 结果
     */
    @Override
    public int deleteCyReimbProcessLogById(String id)
    {
        return cyReimbProcessLogMapper.deleteCyReimbProcessLogById(id);
    }

    /**
     * 记录流程日志
     * 
     * @param applicationId 申请ID
     * @param applicationNo 申请单号
     * @param processType 流程类型
     * @param fromStatus 变更前状态
     * @param toStatus 变更后状态
     * @param operatorId 操作人ID
     * @param operatorName 操作人姓名
     * @param operatorRole 操作人角色
     * @param remark 备注
     * @return 结果
     */
    @Override
    public int recordProcessLog(String applicationId, String applicationNo, String processType, 
                                 String fromStatus, String toStatus, String operatorId, 
                                 String operatorName, String operatorRole, String remark)
    {
        CyReimbProcessLog log = new CyReimbProcessLog();
        log.setId(UUID.randomUUID().toString().replace("-", ""));
        log.setApplicationId(applicationId);
        log.setApplicationNo(applicationNo);
        log.setProcessType(processType);
        log.setFromStatus(fromStatus);
        log.setToStatus(toStatus);
        log.setOperatorId(operatorId);
        log.setOperatorName(operatorName);
        log.setOperatorRole(operatorRole);
        log.setOperateTime(new Date());
        log.setRemark(remark);
        log.setCreateTime(new Date());
        
        return cyReimbProcessLogMapper.insertCyReimbProcessLog(log);
    }
}
