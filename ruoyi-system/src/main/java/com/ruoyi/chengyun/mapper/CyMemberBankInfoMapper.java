package com.ruoyi.chengyun.mapper;

import com.ruoyi.chengyun.domain.CyMemberBankInfo;

import java.util.List;

public interface CyMemberBankInfoMapper
{
    CyMemberBankInfo selectCyMemberBankInfoById(String id);

    CyMemberBankInfo selectDefaultByMemberId(String memberId);

    List<CyMemberBankInfo> selectCyMemberBankInfoList(CyMemberBankInfo cyMemberBankInfo);

    int insertCyMemberBankInfo(CyMemberBankInfo cyMemberBankInfo);

    int updateCyMemberBankInfo(CyMemberBankInfo cyMemberBankInfo);

    int clearDefaultByMemberId(String memberId);
}
