package com.ruoyi.chengyun.service;

import com.ruoyi.chengyun.domain.CyReimbLodgingInfo;

import java.util.List;

public interface ICyReimbLodgingInfoService
{
    CyReimbLodgingInfo selectCyReimbLodgingInfoById(String id);

    List<CyReimbLodgingInfo> selectCyReimbLodgingInfoByApplicationId(String applicationId);

    int insertCyReimbLodgingInfo(CyReimbLodgingInfo cyReimbLodgingInfo);

    int updateCyReimbLodgingInfo(CyReimbLodgingInfo cyReimbLodgingInfo);

    int deleteCyReimbLodgingInfoById(String id);

    int deleteCyReimbLodgingInfoByApplicationId(String applicationId);
}
