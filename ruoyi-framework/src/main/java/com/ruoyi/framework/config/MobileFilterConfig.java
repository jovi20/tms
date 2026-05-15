package com.ruoyi.framework.config;

import javax.servlet.DispatcherType;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.ruoyi.framework.web.filter.MobileBodyCacheFilter;

@Configuration
public class MobileFilterConfig
{
    @Bean
    public FilterRegistrationBean<MobileBodyCacheFilter> mobileBodyCacheFilterRegistration()
    {
        FilterRegistrationBean<MobileBodyCacheFilter> registration = new FilterRegistrationBean<>();
        registration.setDispatcherTypes(DispatcherType.REQUEST);
        registration.setFilter(new MobileBodyCacheFilter());
        registration.addUrlPatterns("/mobile/*");
        registration.setName("mobileBodyCacheFilter");
        registration.setOrder(FilterRegistrationBean.HIGHEST_PRECEDENCE + 1);
        return registration;
    }
}
