package com.ruoyi.chengyun.mapper;

import java.util.List;
import com.ruoyi.chengyun.domain.CyReimbCategoryDetail;

/**
 * 报销申请类目明细Mapper接口
 * 
 * @author ruoyi
 * @date 2026-04-27
 */
public interface CyReimbCategoryDetailMapper 
{
    /**
     * 查询报销申请类目明细
     * 
     * @param id 报销申请类目明细主键
     * @return 报销申请类目明细
     */
    public CyReimbCategoryDetail selectCyReimbCategoryDetailById(String id);

    /**
     * 根据申请单ID查询类目明细列表
     * 
     * @param applicationId 申请单ID
     * @return 报销申请类目明细集合
     */
    public List<CyReimbCategoryDetail> selectCyReimbCategoryDetailByApplicationId(String applicationId);

    /**
     * 新增报销申请类目明细
     * 
     * @param cyReimbCategoryDetail 报销申请类目明细
     * @return 结果
     */
    public int insertCyReimbCategoryDetail(CyReimbCategoryDetail cyReimbCategoryDetail);

    /**
     * 批量新增报销申请类目明细
     * 
     * @param categoryDetails 报销申请类目明细列表
     * @return 结果
     */
    public int batchInsertCyReimbCategoryDetail(List<CyReimbCategoryDetail> categoryDetails);

    /**
     * 修改报销申请类目明细
     * 
     * @param cyReimbCategoryDetail 报销申请类目明细
     * @return 结果
     */
    public int updateCyReimbCategoryDetail(CyReimbCategoryDetail cyReimbCategoryDetail);

    /**
     * 删除报销申请类目明细
     * 
     * @param id 报销申请类目明细主键
     * @return 结果
     */
    public int deleteCyReimbCategoryDetailById(String id);

    /**
     * 根据申请单ID删除类目明细
     * 
     * @param applicationId 申请单ID
     * @return 结果
     */
    public int deleteCyReimbCategoryDetailByApplicationId(String applicationId);
}
