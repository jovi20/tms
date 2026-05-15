package com.ruoyi.chengyun.mapper;

import java.util.List;
import com.ruoyi.chengyun.domain.CyReimbProcessLog;

/**
 * 报销申请流程记录Mapper接口
 * 
 * @author ruoyi
 * @date 2026-04-28
 */
public interface CyReimbProcessLogMapper 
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
     * 删除报销申请流程记录
     * 
     * @param id 报销申请流程记录主键
     * @return 结果
     */
    public int deleteCyReimbProcessLogById(String id);

    /**
     * 批量删除报销申请流程记录
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCyReimbProcessLogByIds(String[] ids);
}
