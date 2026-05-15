package com.ruoyi.chengyun.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.chengyun.domain.CyPaperReimbUpload;

public interface CyPaperReimbUploadMapper
{
    public int insert(CyPaperReimbUpload upload);

    public List<CyPaperReimbUpload> selectByConnectionId(@Param("connectionId") String connectionId);

    public List<CyPaperReimbUpload> selectPendingByConnectionId(@Param("connectionId") String connectionId);

    public List<CyPaperReimbUpload> selectByManagerUserId(@Param("managerUserId") String managerUserId);

    public List<CyPaperReimbUpload> selectByReimbApplicationId(@Param("reimbApplicationId") String reimbApplicationId);

    public int bindApplicationByConnectionId(@Param("connectionId") String connectionId,
                                             @Param("reimbApplicationId") String reimbApplicationId);

    public int update(CyPaperReimbUpload upload);
}
