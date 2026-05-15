package com.ruoyi.chengyun.service;

import com.ruoyi.chengyun.domain.CyMemberBankInfo;

public interface ICyMemberBankInfoService
{
    CyMemberBankInfo selectCyMemberBankInfoById(String id);

    CyMemberBankInfo selectDefaultByMemberId(String memberId);

    int saveOrUpdateDefault(CyMemberBankInfo cyMemberBankInfo);
}
