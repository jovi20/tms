package com.ruoyi.chengyun.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.chengyun.domain.CyCompanyPolicyConfig;

/**
 * 企业政策配置主表 Mapper接口
 * 
 * @author ruoyi
 */
public interface CyCompanyPolicyConfigMapper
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
    public CyCompanyPolicyConfig selectByCompanyAndReimbType(@Param("companyId") String companyId, @Param("reimbType") String reimbType);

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
     * 删除企业政策配置
     * 
     * @param id 企业政策配置ID
     * @return 结果
     */
    public int deleteCyCompanyPolicyConfigById(String id);

    /**
     * 批量删除企业政策配置
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deleteCyCompanyPolicyConfigByIds(String[] ids);
}
