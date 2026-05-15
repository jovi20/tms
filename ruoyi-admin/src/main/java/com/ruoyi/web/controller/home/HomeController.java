package com.ruoyi.web.controller.home;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 官网首页
 */
@Controller
public class HomeController
{
    @GetMapping("/")
    public String index()
    {
        return "home/index";
    }
}
