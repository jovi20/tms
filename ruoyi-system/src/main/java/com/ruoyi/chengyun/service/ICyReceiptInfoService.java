package com.ruoyi.chengyun.service;

import java.util.List;
import com.ruoyi.chengyun.domain.CyReceiptInfo;

/**
 * 票据信息Service接口
 * 
 * @author ruoyi
 */
public interface ICyReceiptInfoService 
{
    /**
     * 查询票据信息
     * 
     * @param id 票据信息主键
     * @return 票据信息
     */
    public CyReceiptInfo selectCyReceiptInfoById(String id);

    /**
     * 根据发票号码查询票据信息
     * 
     * @param invoiceNumber 发票号码
     * @return 票据信息
     */
    public CyReceiptInfo selectByInvoiceNumber(String invoiceNumber);

    /**
     * 查询票据信息列表
     * 
     * @param cyReceiptInfo 票据信息
     * @return 票据信息集合
     */
    public List<CyReceiptInfo> selectCyReceiptInfoList(CyReceiptInfo cyReceiptInfo);

    /**
     * 新增票据信息
     * 
     * @param cyReceiptInfo 票据信息
     * @return 结果
     */
    public int insertCyReceiptInfo(CyReceiptInfo cyReceiptInfo);

    /**
     * 修改票据信息
     * 
     * @param cyReceiptInfo 票据信息
     * @return 结果
     */
    public int updateCyReceiptInfo(CyReceiptInfo cyReceiptInfo);

    /**
     * 批量删除票据信息
     * 
     * @param ids 需要删除的票据信息主键集合
     * @return 结果
     */
    public int deleteCyReceiptInfoByIds(String[] ids);

    /**
     * 删除票据信息信息
     * 
     * @param id 票据信息主键
     * @return 结果
     */
    public int deleteCyReceiptInfoById(String id);
}
