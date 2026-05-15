package com.ruoyi.web.controller.chengyun;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import com.ruoyi.chengyun.mapper.CyCityMapper;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;

@Controller
@RequestMapping("/chengyun/city")
public class CyCityController extends BaseController
{
    @Autowired
    private CyCityMapper cityMapper;

    @GetMapping("/cityLevel2List")
    @ResponseBody
    public AjaxResult cityLevel2List()
    {
        return AjaxResult.success(cityMapper.selectCityListByLevel(2));
    }

    @Anonymous
    @GetMapping("/mobileCityLevel2List")
    @ResponseBody
    public AjaxResult mobileCityLevel2List()
    {
        return AjaxResult.success(cityMapper.selectCityListByLevel(2));
    }
}
