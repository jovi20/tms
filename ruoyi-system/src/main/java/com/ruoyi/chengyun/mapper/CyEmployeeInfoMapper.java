package com.ruoyi.chengyun.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.chengyun.domain.CyEmployeeInfo;

public interface CyEmployeeInfoMapper
{
    public CyEmployeeInfo selectCyEmployeeInfoByEmployeeId(@Param("employeeId") String employeeId);

    public int insertIgnoreCyEmployeeInfo(CyEmployeeInfo cyEmployeeInfo);

    public List<CyEmployeeInfo> searchEmployeeByName(@Param("employeeName") String employeeName);

    public List<CyEmployeeInfo> selectEmployeesByMobileAndName(@Param("mobile") String mobile,
                                                               @Param("employeeName") String employeeName);

    public int updateMobileByEmployeeId(@Param("employeeId") String employeeId, @Param("mobile") String mobile);

    public int updateAppPassword(@Param("employeeId") String employeeId,
                                 @Param("appPassword") String appPassword,
                                 @Param("appSalt") String appSalt,
                                 @Param("appForceReset") String appForceReset);

    public int updateAppLastLoginTime(@Param("employeeId") String employeeId);
}
