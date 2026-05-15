package com.ruoyi.chengyun.service;

import java.util.List;
import com.ruoyi.chengyun.domain.CyReimbProcessLog;

/**
 * 报销申请流程记录Service接口
 * 
 * @author ruoyi
 * @date 2026-04-28
 */
public interface ICyReimbProcessLogService 
{
    /**
     * 查询报销申请流程记录
     * 
     * @param id 报销申请流程记录主键
     * @return 报销申请流程记录
     */
    public CyReimbProcessLog selectCyReimbProcessLogById(String id);

    /**
     * 查询报销申请流程记录列表
     * 
     * @param cyReimbProcessLog 报销申请流程记录
     * @return 报销申请流程记录集合
     */
    public List<CyReimbProcessLog> selectCyReimbProcessLogList(CyReimbProcessLog cyReimbProcessLog);

    /**
     * 根据申请ID查询流程记录列表
     * 
     * @param applicationId 申请ID
     * @return 流程记录集合
     */
    public List<CyReimbProcessLog> selectCyReimbProcessLogByApplicationId(String applicationId);

    /**
     * 新增报销申请流程记录
     * 
     * @param cyReimbProcessLog 报销申请流程记录
     * @return 结果
     */
    public int insertCyReimbProcessLog(CyReimbProcessLog cyReimbProcessLog);

    /**
     * 修改报销申请流程记录
     * 
     * @param cyReimbProcessLog 报销申请流程记录
     * @return 结果
     */
    public int updateCyReimbProcessLog(CyReimbProcessLog cyReimbProcessLog);

    /**
     * 批量删除报销申请流程记录
     * 
     * @param ids 需要删除的报销申请流程记录主键集合
     * @return 结果
     */
    public int deleteCyReimbProcessLogByIds(String[] ids);

    /**
     * 删除报销申请流程记录信息
     * 
     * @param id 报销申请流程记录主键
     * @return 结果
     */
    public int deleteCyReimbProcessLogById(String id);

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
    public int recordProcessLog(String applicationId, String applicationNo, String processType, 
                                 String fromStatus, String toStatus, String operatorId, 
                                 String operatorName, String operatorRole, String remark);
}
