package com.ruoyi.chengyun.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.chengyun.domain.CyCompanyPolicyCityRel;

/**
 * 企业政策配置-城市关联表 Mapper接口
 * 
 * @author ruoyi
 */
public interface CyCompanyPolicyCityRelMapper
{
    /**
     * 查询城市关联
     * 
     * @param id 城市关联ID
     * @return 城市关联
     */
    public CyCompanyPolicyCityRel selectCyCompanyPolicyCityRelById(String id);

    /**
     * 根据城市限额ID查询城市列表
     * 
     * @param cityLimitId 城市限额ID
     * @return 城市关联集合
     */
    public List<CyCompanyPolicyCityRel> selectByCityLimitId(String cityLimitId);

    /**
     * 新增城市关联
     * 
     * @param cyCompanyPolicyCityRel 城市关联
     * @return 结果
     */
    public int insertCyCompanyPolicyCityRel(CyCompanyPolicyCityRel cyCompanyPolicyCityRel);

    /**
     * 批量新增城市关联
     * 
     * @param cityRels 城市关联列表
     * @return 结果
     */
    public int batchInsertCityRel(List<CyCompanyPolicyCityRel> cityRels);

    /**
     * 删除城市关联
     * 
     * @param id 城市关联ID
     * @return 结果
     */
    public int deleteCyCompanyPolicyCityRelById(String id);

    /**
     * 根据城市限额ID删除城市关联
     * 
     * @param cityLimitId 城市限额ID
     * @return 结果
     */
    public int deleteByCityLimitId(String cityLimitId);
}
