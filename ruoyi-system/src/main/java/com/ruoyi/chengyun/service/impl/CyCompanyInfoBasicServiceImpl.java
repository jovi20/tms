package com.ruoyi.chengyun.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.chengyun.mapper.CyCompanyInfoBasicMapper;
import com.ruoyi.chengyun.domain.CyCompanyInfoBasic;
import com.ruoyi.chengyun.service.ICyCompanyInfoBasicService;

/**
 * 公司基本信息Service业务层处理
 * 
 * @author ruoyi
 */
@Service
public class CyCompanyInfoBasicServiceImpl implements ICyCompanyInfoBasicService
{
    @Autowired
    private CyCompanyInfoBasicMapper cyCompanyInfoBasicMapper;

    /**
     * 根据公司ID查询公司信息
     * 
     * @param companyId 公司ID
     * @return 公司信息
     */
    @Override
    @DataSource(DataSourceType.SLAVE)
    public CyCompanyInfoBasic selectCompanyById(String companyId)
    {
        return cyCompanyInfoBasicMapper.selectCompanyById(companyId);
    }

    /**
     * 查询公司基本信息列表
     * 
     * @param cyCompanyInfoBasic 公司基本信息
     * @return 公司基本信息
     */
    @Override
    @DataSource(DataSourceType.SLAVE)
    public List<CyCompanyInfoBasic> selectCyCompanyInfoBasicList(CyCompanyInfoBasic cyCompanyInfoBasic)
    {
        return cyCompanyInfoBasicMapper.selectCyCompanyInfoBasicList(cyCompanyInfoBasic);
    }
}
