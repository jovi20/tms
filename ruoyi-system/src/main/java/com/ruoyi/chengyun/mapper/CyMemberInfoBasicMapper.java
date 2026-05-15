package com.ruoyi.chengyun.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.chengyun.domain.CyMemberInfoBasic;

/**
 * 人员基本信息Mapper接口
 * 
 * @author ruoyi
 */
public interface CyMemberInfoBasicMapper
{
    /**
     * 根据人员ID查询人员信息
     * 
     * @param id 人员ID
     * @return 人员信息
     */
    public CyMemberInfoBasic selectMemberByMemberId(@Param("id") String id);

    public List<String> selectAppMobileColumnNames();

    public List<CyMemberInfoBasic> selectMembersByMobileAndName(@Param("mobileColumn") String mobileColumn,
                                                                @Param("mobile") String mobile,
                                                                @Param("name") String name);
}
