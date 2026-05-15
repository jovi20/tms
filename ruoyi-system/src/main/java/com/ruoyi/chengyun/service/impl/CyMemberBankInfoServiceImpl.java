package com.ruoyi.chengyun.service.impl;

import com.ruoyi.chengyun.domain.CyMemberBankInfo;
import com.ruoyi.chengyun.mapper.CyMemberBankInfoMapper;
import com.ruoyi.chengyun.service.ICyMemberBankInfoService;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.uuid.IdUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CyMemberBankInfoServiceImpl implements ICyMemberBankInfoService
{
    @Autowired
    private CyMemberBankInfoMapper cyMemberBankInfoMapper;

    @Override
    public CyMemberBankInfo selectCyMemberBankInfoById(String id)
    {
        return cyMemberBankInfoMapper.selectCyMemberBankInfoById(id);
    }

    @Override
    public CyMemberBankInfo selectDefaultByMemberId(String memberId)
    {
        return cyMemberBankInfoMapper.selectDefaultByMemberId(memberId);
    }

    @Override
    public int saveOrUpdateDefault(CyMemberBankInfo cyMemberBankInfo)
    {
        CyMemberBankInfo existing = cyMemberBankInfoMapper.selectDefaultByMemberId(cyMemberBankInfo.getMemberId());
        cyMemberBankInfoMapper.clearDefaultByMemberId(cyMemberBankInfo.getMemberId());

        cyMemberBankInfo.setIsDefault("1");
        cyMemberBankInfo.setStatus("0");

        if (existing != null)
        {
            existing.setAccountName(cyMemberBankInfo.getAccountName());
            existing.setBankName(cyMemberBankInfo.getBankName());
            existing.setPaySysBankCode(cyMemberBankInfo.getPaySysBankCode());
            existing.setBankCardNo(cyMemberBankInfo.getBankCardNo());
            existing.setIsDefault("1");
            existing.setStatus("0");
            existing.setUpdateTime(DateUtils.getNowDate());
            existing.setUpdateBy(cyMemberBankInfo.getUpdateBy());
            return cyMemberBankInfoMapper.updateCyMemberBankInfo(existing);
        }

        cyMemberBankInfo.setId(IdUtils.fastSimpleUUID());
        cyMemberBankInfo.setCreateTime(DateUtils.getNowDate());
        return cyMemberBankInfoMapper.insertCyMemberBankInfo(cyMemberBankInfo);
    }
}
