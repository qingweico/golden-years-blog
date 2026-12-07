package cn.qingweico.admin.ruoyi.framework.web.service;

import cn.qingweico.admin.ruoyi.common.core.domain.entity.SysUser;
import cn.qingweico.admin.ruoyi.system.service.ISysUserService;
import cn.qingweico.global.RedisConst;
import cn.qingweico.util.RedisCache;
import org.springframework.stereotype.Component;

@Component
public class SysPasswordService {
    private final ISysUserService users;
    private final RedisCache cache;

    public SysPasswordService(ISysUserService users, RedisCache cache) {
        this.users = users;
        this.cache = cache;
    }

    public void clearLoginRecordCache(String username) {
        SysUser user = users.selectUserByUserName(username);
        if (user != null) {
            cache.del(RedisConst.USER_ATTEMPT_LOGIN + user.getUserId());
        }
    }
}
