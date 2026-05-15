package com.ruoyi.chengyun.mapper;

import java.util.List;
import com.ruoyi.chengyun.domain.ClientCompanyAccount;

public interface ClientCompanyAccountMapper
{
    public ClientCompanyAccount selectById(String id);

    public ClientCompanyAccount selectByLoginName(String loginName);

    public List<ClientCompanyAccount> selectList(ClientCompanyAccount account);

    public int insert(ClientCompanyAccount account);

    public int update(ClientCompanyAccount account);

    public int deleteById(String id);
}
