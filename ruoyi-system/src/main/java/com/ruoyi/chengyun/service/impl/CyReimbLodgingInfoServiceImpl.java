package com.ruoyi.chengyun.service.impl;

import com.ruoyi.chengyun.domain.CyReimbLodgingInfo;
import com.ruoyi.chengyun.mapper.CyReimbLodgingInfoMapper;
import com.ruoyi.chengyun.service.ICyReimbLodgingInfoService;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CyReimbLodgingInfoServiceImpl implements ICyReimbLodgingInfoService
{
    @Autowired
    private CyReimbLodgingInfoMapper cyReimbLodgingInfoMapper;

    @Override
    public CyReimbLodgingInfo selectCyReimbLodgingInfoById(String id)
    {
        return cyReimbLodgingInfoMapper.selectCyReimbLodgingInfoById(id);
    }

    @Override
    public List<CyReimbLodgingInfo> selectCyReimbLodgingInfoByApplicationId(String applicationId)
    {
        return cyReimbLodgingInfoMapper.selectCyReimbLodgingInfoByApplicationId(applicationId);
    }

    @Override
    public int insertCyReimbLodgingInfo(CyReimbLodgingInfo cyReimbLodgingInfo)
    {
        cyReimbLodgingInfo.setCreateTime(DateUtils.getNowDate());
        return cyReimbLodgingInfoMapper.insertCyReimbLodgingInfo(cyReimbLodgingInfo);
    }

    @Override
    public int updateCyReimbLodgingInfo(CyReimbLodgingInfo cyReimbLodgingInfo)
    {
        cyReimbLodgingInfo.setUpdateTime(DateUtils.getNowDate());
        return cyReimbLodgingInfoMapper.updateCyReimbLodgingInfo(cyReimbLodgingInfo);
    }

    @Override
    public int deleteCyReimbLodgingInfoById(String id)
    {
        return cyReimbLodgingInfoMapper.deleteCyReimbLodgingInfoById(id);
    }

    @Override
    public int deleteCyReimbLodgingInfoByApplicationId(String applicationId)
    {
        return cyReimbLodgingInfoMapper.deleteCyReimbLodgingInfoByApplicationId(applicationId);
    }
}
