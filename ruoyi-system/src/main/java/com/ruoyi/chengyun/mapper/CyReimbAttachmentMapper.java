package com.ruoyi.chengyun.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.chengyun.domain.CyReimbAttachment;

public interface CyReimbAttachmentMapper
{
    public int insert(CyReimbAttachment attachment);

    public CyReimbAttachment selectById(@Param("id") String id);

    public List<CyReimbAttachment> selectByApplicationId(@Param("applicationId") String applicationId);

    public List<CyReimbAttachment> selectByUploadToken(@Param("uploadToken") String uploadToken);

    public List<CyReimbAttachment> selectByConnectionId(@Param("connectionId") String connectionId);

    public int countByApplicationOrToken(@Param("applicationId") String applicationId,
                                         @Param("uploadToken") String uploadToken);

    public int countByConnectionId(@Param("connectionId") String connectionId);

    public int bindUploadToken(@Param("uploadToken") String uploadToken,
                               @Param("applicationId") String applicationId,
                               @Param("companyId") String companyId,
                               @Param("employeeId") String employeeId);

    public int bindConnection(@Param("connectionId") String connectionId,
                              @Param("applicationId") String applicationId,
                              @Param("companyId") String companyId,
                              @Param("employeeId") String employeeId);

    public int softDeleteById(@Param("id") String id);
}
