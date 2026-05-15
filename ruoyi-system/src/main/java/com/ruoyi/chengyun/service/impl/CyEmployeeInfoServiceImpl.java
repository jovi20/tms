package com.ruoyi.chengyun.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.chengyun.domain.CyCompanyInfoBasic;
import com.ruoyi.chengyun.domain.CyEmployeeInfo;
import com.ruoyi.chengyun.domain.CyMemberInfoBasic;
import com.ruoyi.chengyun.mapper.CyEmployeeInfoMapper;
import com.ruoyi.chengyun.service.ICyEmployeeInfoService;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.common.utils.StringUtils;

@Service
public class CyEmployeeInfoServiceImpl implements ICyEmployeeInfoService
{
    @Autowired
    private CyEmployeeInfoMapper cyEmployeeInfoMapper;

    @Override
    @DataSource(DataSourceType.MASTER)
    public int saveIfAbsent(CyMemberInfoBasic member, CyCompanyInfoBasic company)
    {
        if (member == null || StringUtils.isEmpty(member.getId()))
        {
            return 0;
        }

        CyEmployeeInfo employeeInfo = new CyEmployeeInfo();
        employeeInfo.setEmployeeId(member.getId());
        employeeInfo.setEmployeeName(member.getName());
        employeeInfo.setIdCardNo(member.getIdCardNo());
        employeeInfo.setCompanyId(member.getBelongCompanyId());
        employeeInfo.setDepartmentId(member.getDepartmentId());
        employeeInfo.setDepartmentName(member.getDepartmentName());
        employeeInfo.setMobile(member.getMobile());
        employeeInfo.setStatus("0");

        if (company != null)
        {
            employeeInfo.setCompanyName(company.getCompanyName());
            employeeInfo.setSubjectName(company.getSubjectName());
        }

        return cyEmployeeInfoMapper.insertIgnoreCyEmployeeInfo(employeeInfo);
    }

    @Override
    @DataSource(DataSourceType.MASTER)
    public List<CyEmployeeInfo> searchEmployeeByName(String employeeName)
    {
        return cyEmployeeInfoMapper.searchEmployeeByName(employeeName);
    }
}
