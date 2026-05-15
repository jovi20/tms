package com.ruoyi.chengyun.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.chengyun.mapper.CyMemberInfoBasicMapper;
import com.ruoyi.chengyun.domain.CyMemberInfoBasic;
import com.ruoyi.chengyun.service.ICyMemberInfoBasicService;

/**
 * 人员基本信息Service业务层处理
 * 
 * @author ruoyi
 */
@Service
public class CyMemberInfoBasicServiceImpl implements ICyMemberInfoBasicService
{
    private static final List<String> MOBILE_COLUMN_WHITELIST = Arrays.asList(
        "mobile", "phone", "telephone", "tel", "phonenumber", "phone_no", "mobile_phone", "contact_phone"
    );

    @Autowired
    private CyMemberInfoBasicMapper cyMemberInfoBasicMapper;

    /**
     * 根据人员ID查询人员信息
     * 
     * @param id 人员ID
     * @return 人员信息
     */
    @Override
    @DataSource(DataSourceType.SLAVE)
    public CyMemberInfoBasic selectMemberByMemberId(String id)
    {
        return cyMemberInfoBasicMapper.selectMemberByMemberId(id);
    }

    @Override
    @DataSource(DataSourceType.SLAVE)
    public List<CyMemberInfoBasic> selectMembersByMobileAndName(String mobile, String name)
    {
        if (StringUtils.isEmpty(mobile) || StringUtils.isEmpty(name))
        {
            return new ArrayList<>();
        }

        String mobileColumn = resolveMobileColumn();
        if (StringUtils.isEmpty(mobileColumn))
        {
            return new ArrayList<>();
        }
        return cyMemberInfoBasicMapper.selectMembersByMobileAndName(mobileColumn, mobile, name);
    }

    private String resolveMobileColumn()
    {
        List<String> columns = cyMemberInfoBasicMapper.selectAppMobileColumnNames();
        if (columns == null)
        {
            return null;
        }

        for (String column : columns)
        {
            if (StringUtils.isEmpty(column))
            {
                continue;
            }
            String normalized = column.toLowerCase();
            if (MOBILE_COLUMN_WHITELIST.contains(normalized))
            {
                return normalized;
            }
        }
        return null;
    }
}
