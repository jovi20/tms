package com.ruoyi.chengyun.service;

import java.util.List;
import java.util.Map;
import com.alibaba.fastjson.JSONObject;
import com.ruoyi.chengyun.domain.CyReimbApplication;
import com.ruoyi.common.core.domain.AjaxResult;

/**
 * 报销申请Service接口
 * 
 * @author ruoyi
 */
public interface ICyReimbApplicationService
{
    /**
     * 查询报销申请
     * 
     * @param id 报销申请主键
     * @return 报销申请
     */
    public CyReimbApplication selectCyReimbApplicationById(String id);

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
     * 批量删除报销申请
     * 
     * @param ids 需要删除的报销申请主键集合
     * @return 结果
     */
    public int deleteCyReimbApplicationByIds(String[] ids);

    /**
     * 删除报销申请信息
     * 
     * @param id 报销申请主键
     * @return 结果
     */
    public int deleteCyReimbApplicationById(String id);

    /**
     * 审核报销申请
     * 
     * @param id 报销申请ID
     * @param status 审核状态：approved-通过，rejected-拒绝
     * @param approveRemark 审批意见
     * @param approverId 审批人ID
     * @return 结果
     */
    public int approveReimbApplication(String id, String status, String approveRemark, String approverId);

}
