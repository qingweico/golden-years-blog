package cn.qingweico.admin.ruoyi.web.controller.monitor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import cn.qingweico.admin.ruoyi.common.annotation.Log;
import cn.qingweico.admin.ruoyi.common.constant.CacheConstants;
import cn.qingweico.admin.ruoyi.common.core.controller.BaseController;
import cn.qingweico.admin.ruoyi.common.core.domain.AjaxResult;
import cn.qingweico.admin.ruoyi.common.core.domain.model.LoginUser;
import cn.qingweico.admin.ruoyi.common.core.page.TableDataInfo;
import cn.qingweico.admin.ruoyi.common.core.redis.RedisCache;
import cn.qingweico.admin.ruoyi.common.enums.BusinessType;
import cn.qingweico.admin.ruoyi.common.utils.StringUtils;
import cn.qingweico.admin.ruoyi.system.domain.SysUserOnline;
import cn.qingweico.admin.ruoyi.system.service.ISysUserOnlineService;

/**
 * 在线用户监控
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/monitor/online")
public class SysUserOnlineController extends BaseController
{
    @Autowired
    private ISysUserOnlineService userOnlineService;

    @Autowired
    private cn.qingweico.security.token.TokenService adminTokens;

    @Autowired
    private RedisCache redisCache;

    @PreAuthorize("@ss.hasPermi('monitor:online:list')")
    @GetMapping("/list")
    public TableDataInfo list(String ipaddr, String userName)
    {
        Collection<String> keys = redisCache.keys(cn.qingweico.global.RedisConst.LOGIN_TOKEN_KEY + "*");
        List<SysUserOnline> userOnlineList = new ArrayList<SysUserOnline>();
        for (String key : keys)
        {
            cn.qingweico.security.entity.LoginUser session = adminTokens.readSession(key);
            if (session == null) {
                continue;
            }
            LoginUser user = new LoginUser();
            cn.qingweico.admin.ruoyi.common.core.domain.entity.SysUser account =
                    new cn.qingweico.admin.ruoyi.common.core.domain.entity.SysUser();
            account.setUserName(session.getUsername());
            user.setUser(account);
            user.setToken(session.getToken());
            user.setIpaddr(session.getIpaddr());
            user.setLoginLocation(session.getLoginLocation());
            user.setBrowser(session.getBrowser());
            user.setOs(session.getOs());
            user.setLoginTime(session.getLoginTime());
            if (StringUtils.isNotEmpty(ipaddr) && StringUtils.isNotEmpty(userName))
            {
                userOnlineList.add(userOnlineService.selectOnlineByInfo(ipaddr, userName, user));
            }
            else if (StringUtils.isNotEmpty(ipaddr))
            {
                userOnlineList.add(userOnlineService.selectOnlineByIpaddr(ipaddr, user));
            }
            else if (StringUtils.isNotEmpty(userName) && StringUtils.isNotNull(user.getUser()))
            {
                userOnlineList.add(userOnlineService.selectOnlineByUserName(userName, user));
            }
            else
            {
                userOnlineList.add(userOnlineService.loginUserToUserOnline(user));
            }
        }
        Collections.reverse(userOnlineList);
        userOnlineList.removeAll(Collections.singleton(null));
        return getDataTable(userOnlineList);
    }

    /**
     * 强退用户
     */
    @PreAuthorize("@ss.hasPermi('monitor:online:forceLogout')")
    @Log(title = "在线用户", businessType = BusinessType.FORCE)
    @DeleteMapping("/{tokenId}")
    public AjaxResult forceLogout(@PathVariable String tokenId)
    {
        redisCache.deleteObject(CacheConstants.LOGIN_TOKEN_KEY + tokenId);
        return success();
    }
}
