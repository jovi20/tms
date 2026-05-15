package com.ruoyi.chengyun.service.impl;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import com.ruoyi.chengyun.domain.CyCompanyInfoBasic;
import com.ruoyi.chengyun.domain.CyEmployeeInfo;
import com.ruoyi.chengyun.domain.CyMemberInfoBasic;
import com.ruoyi.chengyun.domain.MobileAuthSession;
import com.ruoyi.chengyun.mapper.CyEmployeeInfoMapper;
import com.ruoyi.chengyun.service.ICyCompanyInfoBasicService;
import com.ruoyi.chengyun.service.ICyEmployeeInfoService;
import com.ruoyi.chengyun.service.ICyMemberInfoBasicService;
import com.ruoyi.chengyun.service.IMobileEmployeeAuthService;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.security.Md5Utils;
import com.ruoyi.common.utils.uuid.IdUtils;

@Service
public class MobileEmployeeAuthServiceImpl implements IMobileEmployeeAuthService
{
    private static final String TOKEN_PREFIX = "mobile:auth:token:";

    private static final long TOKEN_EXPIRE_DAYS = 7L;

    @Autowired
    private ICyMemberInfoBasicService memberInfoService;

    @Autowired
    private ICyCompanyInfoBasicService companyInfoService;

    @Autowired
    private ICyEmployeeInfoService employeeInfoService;

    @Autowired
    private CyEmployeeInfoMapper employeeInfoMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public AjaxResult login(String mobile, String employeeName, String password)
    {
        mobile = StringUtils.trim(mobile);
        employeeName = StringUtils.trim(employeeName);
        password = StringUtils.trim(password);

        if (StringUtils.isEmpty(mobile))
        {
            return AjaxResult.error("请输入手机号");
        }
        if (StringUtils.isEmpty(employeeName))
        {
            return AjaxResult.error("请输入姓名");
        }
        if (StringUtils.isEmpty(password))
        {
            return AjaxResult.error("请输入密码");
        }

        LoginMatch loginMatch = findLoginEmployee(mobile, employeeName);
        if (StringUtils.isNotEmpty(loginMatch.getErrorMessage()))
        {
            return AjaxResult.error(loginMatch.getErrorMessage());
        }
        CyEmployeeInfo employee = loginMatch.getEmployee();

        boolean initialPasswordMode = StringUtils.isEmpty(employee.getAppPassword());
        boolean passwordMatched = initialPasswordMode
            ? matchesInitialPassword(employee, password)
            : matchesAppPassword(employee, password);
        if (!passwordMatched)
        {
            return AjaxResult.error("密码错误");
        }

        boolean resetRequired = initialPasswordMode || !"0".equals(employee.getAppForceReset());
        employeeInfoMapper.updateAppLastLoginTime(employee.getEmployeeId());
        MobileAuthSession session = createSession(employee, mobile, resetRequired);
        return AjaxResult.success(buildSessionData(session));
    }

    @Override
    public AjaxResult resetPassword(String token, String oldPassword, String newPassword)
    {
        MobileAuthSession session = validateToken(token);
        if (session == null)
        {
            return unauthorizedResult();
        }

        oldPassword = StringUtils.trim(oldPassword);
        newPassword = StringUtils.trim(newPassword);
        if (StringUtils.isEmpty(oldPassword))
        {
            return AjaxResult.error("请输入当前密码");
        }
        if (StringUtils.isEmpty(newPassword) || newPassword.length() < 6 || newPassword.length() > 32)
        {
            return AjaxResult.error("新密码长度必须为6到32位");
        }
        if (oldPassword.equals(newPassword))
        {
            return AjaxResult.error("新密码不能与当前密码一致");
        }

        CyEmployeeInfo employee = employeeInfoMapper.selectCyEmployeeInfoByEmployeeId(session.getEmployeeId());
        if (employee == null)
        {
            return AjaxResult.error("员工信息不存在");
        }

        boolean oldMatched = StringUtils.isEmpty(employee.getAppPassword())
            ? matchesInitialPassword(employee, oldPassword)
            : matchesAppPassword(employee, oldPassword);
        if (!oldMatched)
        {
            return AjaxResult.error("当前密码错误");
        }
        if (matchesInitialPassword(employee, newPassword))
        {
            return AjaxResult.error("新密码不能继续使用身份证后六位");
        }

        String salt = IdUtils.fastSimpleUUID().substring(0, 6);
        String encrypted = encryptPassword(employee.getEmployeeId(), newPassword, salt);
        employeeInfoMapper.updateAppPassword(employee.getEmployeeId(), encrypted, salt, "0");

        session.setResetRequired(false);
        saveSession(session);
        return AjaxResult.success(buildSessionData(session));
    }

    @Override
    public AjaxResult me(String token)
    {
        MobileAuthSession session = validateToken(token);
        if (session == null)
        {
            return unauthorizedResult();
        }
        return AjaxResult.success(buildSessionData(session));
    }

    @Override
    public void logout(String token)
    {
        token = normalizeToken(token);
        if (StringUtils.isNotEmpty(token))
        {
            redisTemplate.delete(buildTokenKey(token));
        }
    }

    @Override
    public MobileAuthSession validateToken(String token)
    {
        token = normalizeToken(token);
        if (StringUtils.isEmpty(token))
        {
            return null;
        }

        Object value = redisTemplate.opsForValue().get(buildTokenKey(token));
        if (!(value instanceof MobileAuthSession))
        {
            return null;
        }
        MobileAuthSession session = (MobileAuthSession) value;
        redisTemplate.expire(buildTokenKey(token), TOKEN_EXPIRE_DAYS, TimeUnit.DAYS);
        return session;
    }

    private LoginMatch findLoginEmployee(String mobile, String employeeName)
    {
        List<CyMemberInfoBasic> slaveMembers = memberInfoService.selectMembersByMobileAndName(mobile, employeeName);
        if (slaveMembers != null && slaveMembers.size() > 1)
        {
            return LoginMatch.error("手机号和姓名匹配到多名员工，请联系管理员处理");
        }
        if (slaveMembers != null && slaveMembers.size() == 1)
        {
            CyMemberInfoBasic member = slaveMembers.get(0);
            member.setMobile(mobile);
            CyCompanyInfoBasic company = null;
            if (StringUtils.isNotEmpty(member.getBelongCompanyId()))
            {
                company = companyInfoService.selectCompanyById(member.getBelongCompanyId());
            }
            employeeInfoService.saveIfAbsent(member, company);
            employeeInfoMapper.updateMobileByEmployeeId(member.getId(), mobile);
            CyEmployeeInfo employee = employeeInfoMapper.selectCyEmployeeInfoByEmployeeId(member.getId());
            return employee == null ? LoginMatch.error("员工信息同步失败，请联系管理员处理") : LoginMatch.success(employee);
        }

        List<CyEmployeeInfo> employees = employeeInfoMapper.selectEmployeesByMobileAndName(mobile, employeeName);
        if (employees == null || employees.isEmpty())
        {
            return LoginMatch.error("手机号或姓名不匹配，请确认后重试");
        }
        if (employees.size() > 1)
        {
            return LoginMatch.error("手机号和姓名匹配到多名员工，请联系管理员处理");
        }
        return LoginMatch.success(employees.get(0));
    }

    private boolean matchesInitialPassword(CyEmployeeInfo employee, String password)
    {
        String idCardNo = StringUtils.trim(employee.getIdCardNo());
        if (idCardNo.length() < 6)
        {
            return false;
        }
        String initialPassword = idCardNo.substring(idCardNo.length() - 6).toUpperCase();
        return initialPassword.equals(StringUtils.trim(password).toUpperCase());
    }

    private boolean matchesAppPassword(CyEmployeeInfo employee, String password)
    {
        if (StringUtils.isEmpty(employee.getAppPassword()) || StringUtils.isEmpty(employee.getAppSalt()))
        {
            return false;
        }
        return employee.getAppPassword().equals(encryptPassword(employee.getEmployeeId(), password, employee.getAppSalt()));
    }

    private String encryptPassword(String employeeId, String password, String salt)
    {
        return Md5Utils.hash(employeeId + password + salt);
    }

    private MobileAuthSession createSession(CyEmployeeInfo employee, String mobile, boolean resetRequired)
    {
        MobileAuthSession session = new MobileAuthSession();
        session.setToken(IdUtils.fastSimpleUUID());
        session.setEmployeeId(employee.getEmployeeId());
        session.setEmployeeName(employee.getEmployeeName());
        session.setMobile(mobile);
        session.setResetRequired(resetRequired);
        session.setLoginTime(new Date());
        saveSession(session);
        return session;
    }

    private void saveSession(MobileAuthSession session)
    {
        redisTemplate.opsForValue().set(buildTokenKey(session.getToken()), session, TOKEN_EXPIRE_DAYS, TimeUnit.DAYS);
    }

    private Map<String, Object> buildSessionData(MobileAuthSession session)
    {
        Map<String, Object> data = new HashMap<>();
        data.put("token", session.getToken());
        data.put("employeeId", session.getEmployeeId());
        data.put("employeeName", session.getEmployeeName());
        data.put("mobile", session.getMobile());
        data.put("resetRequired", session.isResetRequired());
        return data;
    }

    private AjaxResult unauthorizedResult()
    {
        return AjaxResult.error("登录已失效，请重新登录").put(AjaxResult.CODE_TAG, 401);
    }

    private String normalizeToken(String token)
    {
        token = StringUtils.trim(token);
        if (token.startsWith("Bearer "))
        {
            return token.substring(7);
        }
        return token;
    }

    private String buildTokenKey(String token)
    {
        return TOKEN_PREFIX + token;
    }

    private static class LoginMatch
    {
        private CyEmployeeInfo employee;

        private String errorMessage;

        static LoginMatch success(CyEmployeeInfo employee)
        {
            LoginMatch match = new LoginMatch();
            match.employee = employee;
            return match;
        }

        static LoginMatch error(String errorMessage)
        {
            LoginMatch match = new LoginMatch();
            match.errorMessage = errorMessage;
            return match;
        }

        CyEmployeeInfo getEmployee()
        {
            return employee;
        }

        String getErrorMessage()
        {
            return errorMessage;
        }
    }
}
