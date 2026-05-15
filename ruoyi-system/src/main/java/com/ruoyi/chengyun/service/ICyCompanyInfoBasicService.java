package com.ruoyi.chengyun.service;

import java.util.List;
import com.ruoyi.chengyun.domain.CyCompanyInfoBasic;

/**
 * 公司基本信息Service接口
 * 
 * @author ruoyi
 */
public interface ICyCompanyInfoBasicService
{
    /**
     * 根据公司ID查询公司信息
     * 
     * @param companyId 公司ID
     * @return 公司信息
     */
    public CyCompanyInfoBasic selectCompanyById(String companyId);

    /**
     * 查询公司基本信息列表
     * 
     * @param cyCompanyInfoBasic 公司基本信息
     * @return 公司基本信息集合
     */
    public List<CyCompanyInfoBasic> selectCyCompanyInfoBasicList(CyCompanyInfoBasic cyCompanyInfoBasic);
}
