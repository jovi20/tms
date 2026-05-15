package com.ruoyi.chengyun.service;

import java.util.List;
import com.ruoyi.chengyun.domain.CyCompanyPolicyConfig;

/**
 * 企业政策配置主表 Service接口
 * 
 * @author ruoyi
 */
public interface ICyCompanyPolicyConfigService
{
    /**
     * 查询企业政策配置
     * 
     * @param id 企业政策配置ID
     * @return 企业政策配置
     */
    public CyCompanyPolicyConfig selectCyCompanyPolicyConfigById(String id);

    /**
     * 根据企业ID和报销类型查询配置
     * 
     * @param companyId 企业ID
     * @param reimbType 报销类型
     * @return 企业政策配置
     */
    public CyCompanyPolicyConfig selectByCompanyAndReimbType(String companyId, String reimbType);

    /**
     * 查询企业政策配置列表
     * 
     * @param cyCompanyPolicyConfig 企业政策配置
     * @return 企业政策配置集合
     */
    public List<CyCompanyPolicyConfig> selectCyCompanyPolicyConfigList(CyCompanyPolicyConfig cyCompanyPolicyConfig);

    /**
     * 新增企业政策配置
     * 
     * @param cyCompanyPolicyConfig 企业政策配置
     * @return 结果
     */
    public int insertCyCompanyPolicyConfig(CyCompanyPolicyConfig cyCompanyPolicyConfig);

    /**
     * 修改企业政策配置
     * 
     * @param cyCompanyPolicyConfig 企业政策配置
     * @return 结果
     */
    public int updateCyCompanyPolicyConfig(CyCompanyPolicyConfig cyCompanyPolicyConfig);

    /**
     * 批量删除企业政策配置
     * 
     * @param ids 需要删除的企业政策配置ID
     * @return 结果
     */
    public int deleteCyCompanyPolicyConfigByIds(String ids);

    /**
     * 删除企业政策配置信息
     * 
     * @param id 企业政策配置ID
     * @return 结果
     */
    public int deleteCyCompanyPolicyConfigById(String id);
}
