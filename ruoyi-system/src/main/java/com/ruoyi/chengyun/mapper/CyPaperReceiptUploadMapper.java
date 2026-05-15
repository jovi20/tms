package com.ruoyi.chengyun.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.chengyun.domain.CyPaperReceiptUpload;

public interface CyPaperReceiptUploadMapper
{
    public int insert(CyPaperReceiptUpload upload);

    public List<CyPaperReceiptUpload> selectPendingByConnectionId(@Param("connectionId") String connectionId);

    public List<CyPaperReceiptUpload> selectByConnectionId(@Param("connectionId") String connectionId);

    public int bindApplicationByConnectionId(@Param("connectionId") String connectionId,
                                             @Param("reimbApplicationId") String reimbApplicationId);
}
