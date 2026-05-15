package com.ruoyi.chengyun.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.chengyun.domain.CyCompanyPolicyCityLimit;

/**
 * 企业政策配置-城市限额明细表 Mapper接口
 * 
 * @author ruoyi
 */
public interface CyCompanyPolicyCityLimitMapper
{
    /**
     * 查询城市限额明细
     * 
     * @param id 城市限额明细ID
     * @return 城市限额明细
     */
    public CyCompanyPolicyCityLimit selectCyCompanyPolicyCityLimitById(String id);

    /**
     * 根据政策配置ID查询城市限额列表
     * 
     * @param policyId 政策配置ID
     * @return 城市限额明细集合
     */
    public List<CyCompanyPolicyCityLimit> selectByPolicyId(String policyId);

    /**
     * 根据类目ID查询城市限额列表
     * 
     * @param categoryId 类目ID
     * @return 城市限额明细集合
     */
    public List<CyCompanyPolicyCityLimit> selectByCategoryId(String categoryId);

    /**
     * 新增城市限额明细
     * 
     * @param cyCompanyPolicyCityLimit 城市限额明细
     * @return 结果
     */
    public int insertCyCompanyPolicyCityLimit(CyCompanyPolicyCityLimit cyCompanyPolicyCityLimit);

    /**
     * 修改城市限额明细
     * 
     * @param cyCompanyPolicyCityLimit 城市限额明细
     * @return 结果
     */
    public int updateCyCompanyPolicyCityLimit(CyCompanyPolicyCityLimit cyCompanyPolicyCityLimit);

    /**
     * 删除城市限额明细
     * 
     * @param id 城市限额明细ID
     * @return 结果
     */
    public int deleteCyCompanyPolicyCityLimitById(String id);

    /**
     * 根据政策配置ID删除城市限额明细
     * 
     * @param policyId 政策配置ID
     * @return 结果
     */
    public int deleteByPolicyId(String policyId);
}
