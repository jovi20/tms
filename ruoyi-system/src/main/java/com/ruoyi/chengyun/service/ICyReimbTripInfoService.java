package com.ruoyi.chengyun.service;

import java.util.List;
import com.ruoyi.chengyun.domain.CyReimbTripInfo;

/**
 * 报销行程信息Service接口
 * 
 * @author ruoyi
 * @date 2026-04-29
 */
public interface ICyReimbTripInfoService 
{
    /**
     * 查询报销行程信息
     * 
     * @param id 报销行程信息主键
     * @return 报销行程信息
     */
    public CyReimbTripInfo selectCyReimbTripInfoById(String id);

    /**
     * 根据申请ID查询行程信息列表
     * 
     * @param applicationId 申请ID
     * @return 行程信息集合
     */
    public List<CyReimbTripInfo> selectCyReimbTripInfoByApplicationId(String applicationId);

    /**
     * 查询报销行程信息列表
     * 
     * @param cyReimbTripInfo 报销行程信息
     * @return 报销行程信息集合
     */
    public List<CyReimbTripInfo> selectCyReimbTripInfoList(CyReimbTripInfo cyReimbTripInfo);

    /**
     * 新增报销行程信息
     * 
     * @param cyReimbTripInfo 报销行程信息
     * @return 结果
     */
    public int insertCyReimbTripInfo(CyReimbTripInfo cyReimbTripInfo);

    /**
     * 修改报销行程信息
     * 
     * @param cyReimbTripInfo 报销行程信息
     * @return 结果
     */
    public int updateCyReimbTripInfo(CyReimbTripInfo cyReimbTripInfo);

    /**
     * 批量删除报销行程信息
     * 
     * @param ids 需要删除的报销行程信息主键集合
     * @return 结果
     */
    public int deleteCyReimbTripInfoByIds(String[] ids);

    /**
     * 删除报销行程信息信息
     * 
     * @param id 报销行程信息主键
     * @return 结果
     */
    public int deleteCyReimbTripInfoById(String id);

    /**
     * 根据申请ID删除行程信息
     *
     * @param applicationId 申请ID
     * @return 结果
     */
    public int deleteCyReimbTripInfoByApplicationId(String applicationId);
}
