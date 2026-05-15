package com.ruoyi.chengyun.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.chengyun.mapper.CyReceiptInfoMapper;
import com.ruoyi.chengyun.domain.CyReceiptInfo;
import com.ruoyi.chengyun.service.ICyReceiptInfoService;

/**
 * 票据信息Service业务层处理
 * 
 * @author ruoyi
 */
@Service
public class CyReceiptInfoServiceImpl implements ICyReceiptInfoService 
{
    @Autowired
    private CyReceiptInfoMapper cyReceiptInfoMapper;

    /**
     * 查询票据信息
     * 
     * @param id 票据信息主键
     * @return 票据信息
     */
    @Override
    public CyReceiptInfo selectCyReceiptInfoById(String id)
    {
        return cyReceiptInfoMapper.selectCyReceiptInfoById(id);
    }

    /**
     * 根据发票号码查询票据信息
     * 
     * @param invoiceNumber 发票号码
     * @return 票据信息
     */
    @Override
    public CyReceiptInfo selectByInvoiceNumber(String invoiceNumber)
    {
        return cyReceiptInfoMapper.selectByInvoiceNumber(invoiceNumber);
    }

    /**
     * 查询票据信息列表
     * 
     * @param cyReceiptInfo 票据信息
     * @return 票据信息
     */
    @Override
    public List<CyReceiptInfo> selectCyReceiptInfoList(CyReceiptInfo cyReceiptInfo)
    {
        return cyReceiptInfoMapper.selectCyReceiptInfoList(cyReceiptInfo);
    }

    /**
     * 新增票据信息
     * 
     * @param cyReceiptInfo 票据信息
     * @return 结果
     */
    @Override
    public int insertCyReceiptInfo(CyReceiptInfo cyReceiptInfo)
    {
        return cyReceiptInfoMapper.insertCyReceiptInfo(cyReceiptInfo);
    }

    /**
     * 修改票据信息
     * 
     * @param cyReceiptInfo 票据信息
     * @return 结果
     */
    @Override
    public int updateCyReceiptInfo(CyReceiptInfo cyReceiptInfo)
    {
        return cyReceiptInfoMapper.updateCyReceiptInfo(cyReceiptInfo);
    }

    /**
     * 批量删除票据信息
     * 
     * @param ids 需要删除的票据信息主键
     * @return 结果
     */
    @Override
    public int deleteCyReceiptInfoByIds(String[] ids)
    {
        return cyReceiptInfoMapper.deleteCyReceiptInfoByIds(ids);
    }

    /**
     * 删除票据信息信息
     * 
     * @param id 票据信息主键
     * @return 结果
     */
    @Override
    public int deleteCyReceiptInfoById(String id)
    {
        return cyReceiptInfoMapper.deleteCyReceiptInfoById(id);
    }
}
