package com.ruoyi.chengyun.mapper;

import java.util.List;
import com.ruoyi.chengyun.domain.CyCity;

public interface CyCityMapper
{
    public List<CyCity> selectCityListByLevel(Integer cityLevel);
}
