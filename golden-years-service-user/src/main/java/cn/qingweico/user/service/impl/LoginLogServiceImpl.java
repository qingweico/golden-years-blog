package cn.qingweico.user.service.impl;

import cn.qingweico.core.service.BaseService;
import cn.qingweico.entity.UserLoginLog;
import cn.qingweico.user.mapper.UserLoginLogMapper;
import cn.qingweico.user.service.LoginLogService;
import cn.qingweico.util.AddressUtil;
import cn.qingweico.util.IpUtils;
import cn.qingweico.util.PagedResult;
import cn.qingweico.util.ServletReqUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import eu.bitwalker.useragentutils.UserAgent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Calendar;
import java.util.Date;

/**
 * @author zqw
 * @date 2021/9/22
 */
@Slf4j
@Service
public class LoginLogServiceImpl extends BaseService implements LoginLogService {

    @Resource
    private UserLoginLogMapper userLoginLogMapper;

    @Transactional(rollbackFor = RuntimeException.class)
    @Override
    public void saveUserLoginLog(String userId) {
        HttpServletRequest request = ServletReqUtils.getRequest();
        final UserAgent userAgent = UserAgent.parseUserAgentString(request.getHeader("User-Agent"));
        String ip = IpUtils.getRequestIp(request);
        String address = "内网IP";
        if (!IpUtils.internalIp(ip)) {
            String[] location = AddressUtil.getRealAddress().split(",", 2);
            if (location.length == 2) {
                ip = location[0];
                address = location[1];
            } else {
                address = AddressUtil.UNKNOWN;
            }
        }
        // 获取客户端操作系统
        String os = userAgent.getOperatingSystem().getName();
        // 获取客户端浏览器
        String browser = userAgent.getBrowser().getName();
        Date timestamp = new Date();
        UserLoginLog userLoginLog = new UserLoginLog();
        userLoginLog.setUserId(userId);
        userLoginLog.setOs(os);
        userLoginLog.setIpaddr(ip);
        userLoginLog.setLoginLocation(address);
        userLoginLog.setBrowser(browser);
        userLoginLog.setLoginTime(timestamp);
        userLoginLogMapper.insert(userLoginLog);
    }
    @Override
    public PagedResult getLoginLogList(String userId,
                                       Integer page,
                                       Integer pageSize) {

        LambdaQueryWrapper<UserLoginLog> lwq = new LambdaQueryWrapper<>();
        lwq.orderByDesc(UserLoginLog::getLoginTime, UserLoginLog::getId);
        lwq.eq(UserLoginLog::getUserId, userId);
        Calendar c = Calendar.getInstance();
        // 只展示用户最近一周的登陆日志
        c.setTime(new Date());
        c.add(Calendar.DATE, -7);
        lwq.ge(UserLoginLog::getLoginTime, c.getTime());
        return queryPage(userLoginLogMapper, lwq, page, pageSize);
    }

    @Override
    public void cleanLoginLog() {
        LambdaQueryWrapper<UserLoginLog> lwq = new LambdaQueryWrapper<>();
        Calendar c = Calendar.getInstance();
        c.setTime(new Date());
        c.add(Calendar.MONTH, -1);
        lwq.le(UserLoginLog::getLoginTime, c.getTime());
        userLoginLogMapper.delete(lwq);
    }
}
