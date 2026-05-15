package com.ruoyi.chengyun.mapper;

import java.util.List;
import com.ruoyi.chengyun.domain.CyReceiptInfo;

/**
 * 票据信息Mapper接口
 * 
 * @author ruoyi
 */
public interface CyReceiptInfoMapper 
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
     * 查询纸质票管理列表
     *
     * @param cyReceiptInfo 票据信息
     * @return 票据信息集合
     */
    public List<CyReceiptInfo> selectPaperReceiptList(CyReceiptInfo cyReceiptInfo);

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
     * 删除票据信息
     * 
     * @param id 票据信息主键
     * @return 结果
     */
    public int deleteCyReceiptInfoById(String id);

    /**
     * 批量删除票据信息
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCyReceiptInfoByIds(String[] ids);
}
