package com.ruoyi.system.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.domain.AdminWorkbenchStats;
import com.ruoyi.system.mapper.AdminWorkbenchStatsMapper;
import com.ruoyi.system.service.IAdminWorkbenchStatsService;

/**
 * 管理端工作台统计Service业务层处理。
 */
@Service
public class AdminWorkbenchStatsServiceImpl implements IAdminWorkbenchStatsService
{
    @Autowired
    private AdminWorkbenchStatsMapper adminWorkbenchStatsMapper;

    @Override
    public AdminWorkbenchStats selectAdminWorkbenchStats()
    {
        AdminWorkbenchStats stats = adminWorkbenchStatsMapper.selectAdminWorkbenchStats();
        return stats == null ? new AdminWorkbenchStats() : stats;
    }
}
