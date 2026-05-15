package com.ruoyi.chengyun.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.chengyun.domain.CyCompanyInfoBasic;

/**
 * 公司基本信息Mapper接口
 * 
 * @author ruoyi
 */
public interface CyCompanyInfoBasicMapper
{
    /**
     * 根据公司ID查询公司信息
     * 
     * @param companyId 公司ID
     * @return 公司信息
     */
    public CyCompanyInfoBasic selectCompanyById(@Param("companyId") String companyId);

    /**
     * 查询公司基本信息列表
     * 
     * @param cyCompanyInfoBasic 公司基本信息
     * @return 公司基本信息集合
     */
    public List<CyCompanyInfoBasic> selectCyCompanyInfoBasicList(CyCompanyInfoBasic cyCompanyInfoBasic);
}
