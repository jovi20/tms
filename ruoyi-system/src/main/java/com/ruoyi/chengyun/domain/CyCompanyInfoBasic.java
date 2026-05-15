package com.ruoyi.chengyun.domain;

import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.core.domain.BaseEntity;


/**
 * 公司基本信息表 t_cy_company_info_basic
 * 
 * @author ruoyi
 */
@Data
public class CyCompanyInfoBasic extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private String id;

    /** 公司名称 */
    private String companyName;

    /** 主体名称 */
    private String subjectName;

    /** 是否已配置（非数据库字段，用于前端展示） */
    private Boolean isConfigured;

    @Override
    public String toString()
    {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("companyName", getCompanyName())
            .append("subjectName", getSubjectName())
            .append("isConfigured", getIsConfigured())
            .toString();
    }
}
