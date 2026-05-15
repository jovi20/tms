package com.ruoyi.chengyun.service;

import java.util.List;
import com.ruoyi.chengyun.domain.CyCompanyInfoBasic;
import com.ruoyi.chengyun.domain.CyEmployeeInfo;
import com.ruoyi.chengyun.domain.CyMemberInfoBasic;

public interface ICyEmployeeInfoService
{
    public int saveIfAbsent(CyMemberInfoBasic member, CyCompanyInfoBasic company);

    public List<CyEmployeeInfo> searchEmployeeByName(String employeeName);
}
