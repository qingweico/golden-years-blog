package cn.qingweico.admin.ruoyi.framework.web.service;

import cn.qingweico.admin.ruoyi.common.core.domain.entity.SysUser;
import cn.qingweico.admin.ruoyi.common.core.domain.model.LoginUser;
import cn.qingweico.admin.ruoyi.common.utils.ServletUtils;
import cn.qingweico.admin.ruoyi.common.utils.spring.SpringUtils;
import cn.qingweico.admin.ruoyi.system.service.ISysUserService;

import javax.servlet.http.HttpServletRequest;

/** Adapts the blog's admin JWT principal to the system management account. */
public final class AdminIdentity {
    private static final String REQUEST_USER = AdminIdentity.class.getName();

    private AdminIdentity() {
    }

    public static LoginUser current() {
        HttpServletRequest request = ServletUtils.getRequest();
        LoginUser cached = (LoginUser) request.getAttribute(REQUEST_USER);
        if (cached != null) {
            return cached;
        }
        cn.qingweico.security.entity.LoginUser principal =
                cn.qingweico.security.utils.SecurityUtils.getLoginUser();
        SysUser user = SpringUtils.getBean(ISysUserService.class)
                .selectUserById(Long.valueOf(principal.getUserId()));
        if (user == null || !"0".equals(user.getStatus()) || !"0".equals(user.getDelFlag())) {
            throw new IllegalStateException("管理账号已停用");
        }
        SysPermissionService permissions = SpringUtils.getBean(SysPermissionService.class);
        LoginUser loginUser = new LoginUser(user.getUserId(), user.getDeptId(), user,
                permissions.getMenuPermission(user));
        request.setAttribute(REQUEST_USER, loginUser);
        return loginUser;
    }
}
