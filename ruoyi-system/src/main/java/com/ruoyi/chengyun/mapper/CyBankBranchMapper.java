package com.ruoyi.chengyun.mapper;

import java.util.List;
import com.ruoyi.chengyun.domain.CyBankBranchMatch;
import org.apache.ibatis.annotations.Param;

public interface CyBankBranchMapper
{
    CyBankBranchMatch selectExactByBankName(@Param("bankName") String bankName);

    CyBankBranchMatch selectBestFuzzyByBankName(@Param("bankName") String bankName);

    List<CyBankBranchMatch> selectBranchCandidates(@Param("keyword") String keyword,
                                                   @Param("keywordChars") List<String> keywordChars,
                                                   @Param("limit") int limit);

    CyBankBranchMatch selectExactByBankNameAndCode(@Param("bankName") String bankName,
                                                   @Param("paySysBankCode") String paySysBankCode);
}
