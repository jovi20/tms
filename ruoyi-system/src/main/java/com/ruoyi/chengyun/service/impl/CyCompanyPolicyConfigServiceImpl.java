package com.ruoyi.chengyun.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.chengyun.mapper.CyCompanyPolicyConfigMapper;
import com.ruoyi.chengyun.domain.CyCompanyPolicyConfig;
import com.ruoyi.chengyun.service.ICyCompanyPolicyConfigService;
import com.ruoyi.common.core.text.Convert;

/**
 * 企业政策配置主表 Service业务层处理
 * 
 * @author ruoyi
 */
@Service
public class CyCompanyPolicyConfigServiceImpl implements ICyCompanyPolicyConfigService 
{
    @Autowired
    private CyCompanyPolicyConfigMapper cyCompanyPolicyConfigMapper;

    /**
     * 查询企业政策配置
     * 
     * @param id 企业政策配置ID
     * @return 企业政策配置
     */
    @Override
    public CyCompanyPolicyConfig selectCyCompanyPolicyConfigById(String id)
    {
        return cyCompanyPolicyConfigMapper.selectCyCompanyPolicyConfigById(id);
    }

    /**
     * 根据企业ID和报销类型查询配置
     * 
     * @param companyId 企业ID
     * @param reimbType 报销类型
     * @return 企业政策配置
     */
    @Override
    public CyCompanyPolicyConfig selectByCompanyAndReimbType(String companyId, String reimbType)
    {
        return cyCompanyPolicyConfigMapper.selectByCompanyAndReimbType(companyId, reimbType);
    }

    /**
     * 查询企业政策配置列表
     * 
     * @param cyCompanyPolicyConfig 企业政策配置
     * @return 企业政策配置
     */
    @Override
    public List<CyCompanyPolicyConfig> selectCyCompanyPolicyConfigList(CyCompanyPolicyConfig cyCompanyPolicyConfig)
    {
        return cyCompanyPolicyConfigMapper.selectCyCompanyPolicyConfigList(cyCompanyPolicyConfig);
    }

    /**
     * 新增企业政策配置
     * 
     * @param cyCompanyPolicyConfig 企业政策配置
     * @return 结果
     */
    @Override
    public int insertCyCompanyPolicyConfig(CyCompanyPolicyConfig cyCompanyPolicyConfig)
    {
        return cyCompanyPolicyConfigMapper.insertCyCompanyPolicyConfig(cyCompanyPolicyConfig);
    }

    /**
     * 修改企业政策配置
     * 
     * @param cyCompanyPolicyConfig 企业政策配置
     * @return 结果
     */
    @Override
    public int updateCyCompanyPolicyConfig(CyCompanyPolicyConfig cyCompanyPolicyConfig)
    {
        return cyCompanyPolicyConfigMapper.updateCyCompanyPolicyConfig(cyCompanyPolicyConfig);
    }

    /**
     * 删除企业政策配置对象
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    public int deleteCyCompanyPolicyConfigByIds(String ids)
    {
        return cyCompanyPolicyConfigMapper.deleteCyCompanyPolicyConfigByIds(Convert.toStrArray(ids));
    }

    /**
     * 删除企业政策配置信息
     * 
     * @param id 企业政策配置ID
     * @return 结果
     */
    @Override
    public int deleteCyCompanyPolicyConfigById(String id)
    {
        return cyCompanyPolicyConfigMapper.deleteCyCompanyPolicyConfigById(id);
    }
}
