package com.ruoyi.chengyun.mapper;

import org.apache.ibatis.annotations.Param;
import com.ruoyi.chengyun.domain.CyScanConnection;

public interface CyScanConnectionMapper
{
    public CyScanConnection selectByConnectionCode(String connectionCode);

    public CyScanConnection selectById(String id);

    public CyScanConnection selectLatestConnectedByUserId(@Param("userId") String userId);

    public int insert(CyScanConnection connection);

    public int update(CyScanConnection connection);
}
