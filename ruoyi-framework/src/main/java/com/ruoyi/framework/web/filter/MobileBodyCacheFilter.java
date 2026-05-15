package com.ruoyi.framework.web.filter;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.framework.web.request.CachedBodyHttpServletRequest;

public class MobileBodyCacheFilter implements Filter
{
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
        throws IOException, ServletException
    {
        if (request instanceof HttpServletRequest && shouldCache((HttpServletRequest) request))
        {
            chain.doFilter(new CachedBodyHttpServletRequest((HttpServletRequest) request), response);
            return;
        }
        chain.doFilter(request, response);
    }

    private boolean shouldCache(HttpServletRequest request)
    {
        String contentType = request.getContentType();
        return StringUtils.isNotEmpty(contentType)
            && contentType.toLowerCase().contains(MediaType.APPLICATION_JSON_VALUE)
            && !"GET".equalsIgnoreCase(request.getMethod());
    }
}
