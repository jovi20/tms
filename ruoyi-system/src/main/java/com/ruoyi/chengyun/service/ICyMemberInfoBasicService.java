package com.ruoyi.chengyun.service;

import java.util.List;
import com.ruoyi.chengyun.domain.CyMemberInfoBasic;

/**
 * 人员基本信息Service接口
 * 
 * @author ruoyi
 */
public interface ICyMemberInfoBasicService
{
    /**
     * 根据人员ID查询人员信息
     * 
     * @param id 人员ID
     * @return 人员信息
     */
    public CyMemberInfoBasic selectMemberByMemberId(String id);

    public List<CyMemberInfoBasic> selectMembersByMobileAndName(String mobile, String name);
}
