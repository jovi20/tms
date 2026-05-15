package com.ruoyi.chengyun.service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.chengyun.domain.CyBankBranchMatch;
import com.ruoyi.chengyun.mapper.CyBankBranchMapper;
import com.ruoyi.chengyun.service.ICyBankBranchService;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.common.utils.StringUtils;

@Service
public class CyBankBranchServiceImpl implements ICyBankBranchService
{
    @Autowired
    private CyBankBranchMapper cyBankBranchMapper;

    @Override
    @DataSource(DataSourceType.ECOLOGY)
    public CyBankBranchMatch recognizePaySysBankCode(String bankName)
    {
        if (StringUtils.isEmpty(bankName))
        {
            return null;
        }

        String normalizedBankName = bankName.trim();
        if (StringUtils.isEmpty(normalizedBankName))
        {
            return null;
        }

        CyBankBranchMatch exactMatch = cyBankBranchMapper.selectExactByBankName(normalizedBankName);
        if (exactMatch != null)
        {
            return exactMatch;
        }
        return cyBankBranchMapper.selectBestFuzzyByBankName(normalizedBankName);
    }

    @Override
    @DataSource(DataSourceType.ECOLOGY)
    public List<CyBankBranchMatch> listBankBranches(String keyword, int limit)
    {
        if (StringUtils.isEmpty(keyword))
        {
            return Collections.emptyList();
        }
        String normalizedKeyword = normalizeKeyword(keyword);
        if (StringUtils.isEmpty(normalizedKeyword))
        {
            return Collections.emptyList();
        }
        int safeLimit = limit <= 0 ? 10 : Math.min(limit, 10);
        return cyBankBranchMapper.selectBranchCandidates(normalizedKeyword, splitKeywordChars(normalizedKeyword), safeLimit);
    }

    @Override
    @DataSource(DataSourceType.ECOLOGY)
    public CyBankBranchMatch matchBankBranch(String bankName, String paySysBankCode)
    {
        if (StringUtils.isEmpty(bankName) || StringUtils.isEmpty(paySysBankCode))
        {
            return null;
        }
        return cyBankBranchMapper.selectExactByBankNameAndCode(bankName.trim(), paySysBankCode.trim());
    }

    private String normalizeKeyword(String keyword)
    {
        String trimmedKeyword = keyword.trim();
        StringBuilder normalizedKeyword = new StringBuilder();
        for (int i = 0; i < trimmedKeyword.length(); i++)
        {
            char ch = trimmedKeyword.charAt(i);
            if (!Character.isWhitespace(ch))
            {
                normalizedKeyword.append(ch);
            }
        }
        return normalizedKeyword.toString();
    }

    private List<String> splitKeywordChars(String keyword)
    {
        List<String> keywordChars = new ArrayList<>();
        for (int i = 0; i < keyword.length(); i++)
        {
            String keywordChar = String.valueOf(keyword.charAt(i));
            if (!keywordChars.contains(keywordChar))
            {
                keywordChars.add(keywordChar);
            }
        }
        return keywordChars;
    }
}
