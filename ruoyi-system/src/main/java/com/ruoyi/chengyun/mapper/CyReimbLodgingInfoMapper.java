package com.ruoyi.chengyun.mapper;

import com.ruoyi.chengyun.domain.CyReimbLodgingInfo;

import java.util.List;

public interface CyReimbLodgingInfoMapper
{
    CyReimbLodgingInfo selectCyReimbLodgingInfoById(String id);

    List<CyReimbLodgingInfo> selectCyReimbLodgingInfoByApplicationId(String applicationId);

    int insertCyReimbLodgingInfo(CyReimbLodgingInfo cyReimbLodgingInfo);

    int updateCyReimbLodgingInfo(CyReimbLodgingInfo cyReimbLodgingInfo);

    int deleteCyReimbLodgingInfoById(String id);

    int deleteCyReimbLodgingInfoByApplicationId(String applicationId);
}
