package com.ruoyi.framework.interceptor;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.ruoyi.chengyun.domain.MobileAuthSession;
import com.ruoyi.chengyun.service.IMobileEmployeeAuthService;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.framework.web.request.CachedBodyHttpServletRequest;

@Component
public class MobileAuthInterceptor implements HandlerInterceptor
{
    public static final String MOBILE_SESSION_ATTRIBUTE = "mobileAuthSession";

    private static final Set<String> PUBLIC_GET_PATHS = new HashSet<>(Arrays.asList(
        "/mobile/app-login",
        "/mobile/app-reset-password",
        "/mobile/index",
        "/mobile/upload",
        "/mobile/submit",
        "/mobile/travel-apply",
        "/mobile/reimb/edit",
        "/mobile/price",
        "/mobile/recent",
        "/mobile/ticket-wallet",
        "/mobile/profile",
        "/mobile/bank-card",
        "/mobile/help-feedback",
        "/mobile/reimb/create",
        "/mobile/reimb/select-receipts",
        "/mobile/reimb/history",
        "/mobile/reimb/detail",
        "/mobile/receipt/detail"
    ));

    private static final Set<String> PUBLIC_DATA_PATHS = new HashSet<>(Arrays.asList(
        "/mobile/receipt/getDictTypes",
        "/mobile/receipt/getDictData"
    ));

    @Autowired
    private IMobileEmployeeAuthService mobileEmployeeAuthService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
        throws Exception
    {
        String path = request.getServletPath();
        if (shouldSkip(request, path))
        {
            return true;
        }

        MobileAuthSession session = mobileEmployeeAuthService.validateToken(readToken(request));
        if (session == null)
        {
            writeJson(response, HttpServletResponse.SC_UNAUTHORIZED, "登录已失效，请重新登录", false);
            return false;
        }
        if (session.isResetRequired() && !"/mobile/auth/resetPassword".equals(path) && !"/mobile/auth/logout".equals(path)
            && !"/mobile/auth/me".equals(path))
        {
            writeJson(response, HttpServletResponse.SC_UNAUTHORIZED, "请先重置初始密码", true);
            return false;
        }

        String headerEmployeeId = request.getHeader("X-Mobile-Employee-Id");
        if (StringUtils.isNotEmpty(headerEmployeeId) && !headerEmployeeId.equals(session.getEmployeeId()))
        {
            writeJson(response, HttpServletResponse.SC_FORBIDDEN, "无权访问其他员工数据", false);
            return false;
        }

        String requestEmployeeId = resolveRequestEmployeeId(request);
        if (StringUtils.isNotEmpty(requestEmployeeId) && !requestEmployeeId.equals(session.getEmployeeId()))
        {
            writeJson(response, HttpServletResponse.SC_FORBIDDEN, "无权访问其他员工数据", false);
            return false;
        }

        request.setAttribute(MOBILE_SESSION_ATTRIBUTE, session);
        return true;
    }

    private boolean shouldSkip(HttpServletRequest request, String path)
    {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod()))
        {
            return true;
        }
        if (path.startsWith("/mobile/auth/") || path.startsWith("/mobile/js/") || path.startsWith("/mobile/css/"))
        {
            return true;
        }
        if (PUBLIC_DATA_PATHS.contains(path))
        {
            return true;
        }
        return "GET".equalsIgnoreCase(request.getMethod()) && PUBLIC_GET_PATHS.contains(path);
    }

    private String readToken(HttpServletRequest request)
    {
        String token = request.getHeader("X-Mobile-Token");
        if (StringUtils.isEmpty(token))
        {
            token = request.getHeader("Authorization");
        }
        return token;
    }

    private String resolveRequestEmployeeId(HttpServletRequest request)
    {
        String employeeId = firstNotEmpty(request.getParameter("employeeId"), request.getParameter("memberId"));
        if (StringUtils.isNotEmpty(employeeId))
        {
            return employeeId;
        }

        String contentType = request.getContentType();
        if (StringUtils.isEmpty(contentType) || !contentType.toLowerCase().contains(MediaType.APPLICATION_JSON_VALUE))
        {
            return null;
        }
        if (!(request instanceof CachedBodyHttpServletRequest))
        {
            return null;
        }
        String body = ((CachedBodyHttpServletRequest) request).getCachedBody();
        if (StringUtils.isEmpty(body))
        {
            return null;
        }
        try
        {
            JSONObject jsonObject = JSON.parseObject(body);
            return firstNotEmpty(jsonObject.getString("employeeId"), jsonObject.getString("memberId"));
        }
        catch (Exception ignored)
        {
            return null;
        }
    }

    private String firstNotEmpty(String first, String second)
    {
        return StringUtils.isNotEmpty(first) ? first : second;
    }

    private void writeJson(HttpServletResponse response, int status, String message, boolean resetRequired)
        throws Exception
    {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        AjaxResult result = AjaxResult.error(message);
        result.put(AjaxResult.CODE_TAG, status);
        result.put("resetRequired", resetRequired);
        response.getWriter().write(JSON.toJSONString(result));
    }
}
