package com.ruoyi.chengyun.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.chengyun.domain.CyCompanyTravelCategory;

/**
 * 企业差旅报销类目启用表 Mapper接口
 * 
 * @author ruoyi
 */
public interface CyCompanyTravelCategoryMapper
{
    /**
     * 查询企业启用的类目列表
     * 
     * @param companyId 企业ID
     * @return 类目集合
     */
    public List<CyCompanyTravelCategory> selectByCompanyId(String companyId);

    /**
     * 查询企业所有类目列表（包括停用的）
     * 
     * @param companyId 企业ID
     * @return 类目集合
     */
    public List<CyCompanyTravelCategory> selectAllByCompanyId(String companyId);

    /**
     * 根据企业ID和类目编码查询
     * 
     * @param companyId 企业ID
     * @param categoryCode 类目编码
     * @return 类目
     */
    public CyCompanyTravelCategory selectByCompanyAndCategory(@Param("companyId") String companyId, @Param("categoryCode") String categoryCode);

    /**
     * 根据类目编码查询（不分企业）
     * 
     * @param cyCompanyTravelCategory 类目查询条件
     * @return 类目集合
     */
    public List<CyCompanyTravelCategory> selectCyCompanyTravelCategoryList(CyCompanyTravelCategory cyCompanyTravelCategory);

    /**
     * 新增类目
     * 
     * @param cyCompanyTravelCategory 类目
     * @return 结果
     */
    public int insertCyCompanyTravelCategory(CyCompanyTravelCategory cyCompanyTravelCategory);

    /**
     * 修改类目
     * 
     * @param cyCompanyTravelCategory 类目
     * @return 结果
     */
    public int updateCyCompanyTravelCategory(CyCompanyTravelCategory cyCompanyTravelCategory);

    /**
     * 删除类目
     * 
     * @param id 类目ID
     * @return 结果
     */
    public int deleteCyCompanyTravelCategoryById(String id);

    /**
     * 批量删除类目
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deleteCyCompanyTravelCategoryByIds(String[] ids);

    /**
     * 更新类目的配置类型
     * 
     * @param companyId 企业ID
     * @param categoryCode 类目编码
     * @param configType 配置类型（1补助 2限额）
     * @param limitType 限额类型（1统一限额 2城市限额）
     * @return 结果
     */
    public int updateConfigType(@Param("companyId") String companyId, 
                                @Param("categoryCode") String categoryCode,
                                @Param("configType") String configType,
                                @Param("limitType") String limitType);
}
