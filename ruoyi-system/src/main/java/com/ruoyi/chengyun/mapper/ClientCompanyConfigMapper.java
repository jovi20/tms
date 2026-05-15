package com.ruoyi.chengyun.mapper;

import java.util.List;
import com.ruoyi.chengyun.domain.ClientCompanyConfig;

public interface ClientCompanyConfigMapper
{
    public ClientCompanyConfig selectById(String id);

    public ClientCompanyConfig selectByCompanyId(String companyId);

    public List<ClientCompanyConfig> selectList(ClientCompanyConfig config);

    public int insert(ClientCompanyConfig config);

    public int update(ClientCompanyConfig config);
}
