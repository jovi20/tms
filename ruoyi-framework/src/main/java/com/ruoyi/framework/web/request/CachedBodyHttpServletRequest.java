package com.ruoyi.framework.web.request;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import javax.servlet.ReadListener;
import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import org.apache.commons.io.IOUtils;

public class CachedBodyHttpServletRequest extends HttpServletRequestWrapper
{
    private final byte[] cachedBody;

    public CachedBodyHttpServletRequest(HttpServletRequest request) throws IOException
    {
        super(request);
        this.cachedBody = IOUtils.toByteArray(request.getInputStream());
    }

    public String getCachedBody()
    {
        return new String(cachedBody, java.nio.charset.StandardCharsets.UTF_8);
    }

    @Override
    public ServletInputStream getInputStream()
    {
        final ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(cachedBody);
        return new ServletInputStream()
        {
            @Override
            public int read()
            {
                return byteArrayInputStream.read();
            }

            @Override
            public boolean isFinished()
            {
                return byteArrayInputStream.available() == 0;
            }

            @Override
            public boolean isReady()
            {
                return true;
            }

            @Override
            public void setReadListener(ReadListener readListener)
            {
            }
        };
    }

    @Override
    public BufferedReader getReader()
    {
        return new BufferedReader(new InputStreamReader(getInputStream(), java.nio.charset.StandardCharsets.UTF_8));
    }
}
