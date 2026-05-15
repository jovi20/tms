package com.ruoyi.chengyun.service;

import java.util.List;
import com.ruoyi.chengyun.domain.CyBankBranchMatch;

public interface ICyBankBranchService
{
    CyBankBranchMatch recognizePaySysBankCode(String bankName);

    List<CyBankBranchMatch> listBankBranches(String keyword, int limit);

    CyBankBranchMatch matchBankBranch(String bankName, String paySysBankCode);
}
