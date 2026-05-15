package com.ruoyi.chengyun.mapper;

import java.util.List;
import com.ruoyi.chengyun.domain.CyReimbApplication;

/**
 * 报销申请Mapper接口
 * 
 * @author ruoyi
 * @date 2026-04-27
 */
public interface CyReimbApplicationMapper 
{
    /**
     * 查询报销申请
     * 
     * @param id 报销申请主键
     * @return 报销申请
     */
    public CyReimbApplication selectCyReimbApplicationById(String id);

    /**
     * 根据申请单号查询报销申请
     * 
     * @param applicationNo 申请单号
     * @return 报销申请
     */
    public CyReimbApplication selectCyReimbApplicationByNo(String applicationNo);

    /**
     * 查询报销申请列表
     * 
     * @param cyReimbApplication 报销申请
     * @return 报销申请集合
     */
    public List<CyReimbApplication> selectCyReimbApplicationList(CyReimbApplication cyReimbApplication);

    /**
     * 新增报销申请
     * 
     * @param cyReimbApplication 报销申请
     * @return 结果
     */
    public int insertCyReimbApplication(CyReimbApplication cyReimbApplication);

    /**
     * 修改报销申请
     * 
     * @param cyReimbApplication 报销申请
     * @return 结果
     */
    public int updateCyReimbApplication(CyReimbApplication cyReimbApplication);

    /**
     * 删除报销申请
     * 
     * @param id 报销申请主键
     * @return 结果
     */
    public int deleteCyReimbApplicationById(String id);

    /**
     * 批量删除报销申请
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCyReimbApplicationByIds(String[] ids);
    
    /**
     * 查询今日创建的报销申请数量
     * 
     * @param dateStr 日期字符串 yyyyMMdd
     * @return 数量
     */
    public int countTodayApplications(String dateStr);
}
