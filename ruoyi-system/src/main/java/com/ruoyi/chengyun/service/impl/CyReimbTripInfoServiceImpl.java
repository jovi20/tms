package com.ruoyi.chengyun.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.chengyun.mapper.CyReimbTripInfoMapper;
import com.ruoyi.chengyun.domain.CyReimbTripInfo;
import com.ruoyi.chengyun.service.ICyReimbTripInfoService;

/**
 * 报销行程信息Service业务层处理
 * 
 * @author ruoyi
 * @date 2026-04-29
 */
@Service
public class CyReimbTripInfoServiceImpl implements ICyReimbTripInfoService 
{
    @Autowired
    private CyReimbTripInfoMapper cyReimbTripInfoMapper;

    /**
     * 查询报销行程信息
     * 
     * @param id 报销行程信息主键
     * @return 报销行程信息
     */
    @Override
    public CyReimbTripInfo selectCyReimbTripInfoById(String id)
    {
        return cyReimbTripInfoMapper.selectCyReimbTripInfoById(id);
    }

    /**
     * 根据申请ID查询行程信息列表
     * 
     * @param applicationId 申请ID
     * @return 行程信息集合
     */
    @Override
    public List<CyReimbTripInfo> selectCyReimbTripInfoByApplicationId(String applicationId)
    {
        return cyReimbTripInfoMapper.selectCyReimbTripInfoByApplicationId(applicationId);
    }

    /**
     * 查询报销行程信息列表
     * 
     * @param cyReimbTripInfo 报销行程信息
     * @return 报销行程信息
     */
    @Override
    public List<CyReimbTripInfo> selectCyReimbTripInfoList(CyReimbTripInfo cyReimbTripInfo)
    {
        return cyReimbTripInfoMapper.selectCyReimbTripInfoList(cyReimbTripInfo);
    }

    /**
     * 新增报销行程信息
     * 
     * @param cyReimbTripInfo 报销行程信息
     * @return 结果
     */
    @Override
    public int insertCyReimbTripInfo(CyReimbTripInfo cyReimbTripInfo)
    {
        cyReimbTripInfo.setCreateTime(DateUtils.getNowDate());
        return cyReimbTripInfoMapper.insertCyReimbTripInfo(cyReimbTripInfo);
    }

    /**
     * 修改报销行程信息
     * 
     * @param cyReimbTripInfo 报销行程信息
     * @return 结果
     */
    @Override
    public int updateCyReimbTripInfo(CyReimbTripInfo cyReimbTripInfo)
    {
        cyReimbTripInfo.setUpdateTime(DateUtils.getNowDate());
        return cyReimbTripInfoMapper.updateCyReimbTripInfo(cyReimbTripInfo);
    }

    /**
     * 批量删除报销行程信息
     * 
     * @param ids 需要删除的报销行程信息主键
     * @return 结果
     */
    @Override
    public int deleteCyReimbTripInfoByIds(String[] ids)
    {
        return cyReimbTripInfoMapper.deleteCyReimbTripInfoByIds(ids);
    }

    /**
     * 删除报销行程信息信息
     * 
     * @param id 报销行程信息主键
     * @return 结果
     */
    @Override
    public int deleteCyReimbTripInfoById(String id)
    {
        return cyReimbTripInfoMapper.deleteCyReimbTripInfoById(id);
    }

    @Override
    public int deleteCyReimbTripInfoByApplicationId(String applicationId)
    {
        return cyReimbTripInfoMapper.deleteCyReimbTripInfoByApplicationId(applicationId);
    }
}
