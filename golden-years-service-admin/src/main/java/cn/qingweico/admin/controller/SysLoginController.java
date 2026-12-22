package cn.qingweico.admin.controller;

import cn.qingweico.admin.service.impl.SysLoginService;
import cn.qingweico.core.base.BaseController;
import cn.qingweico.entity.model.LoginBody;
import cn.qingweico.result.Response;
import cn.qingweico.result.Result;
import cn.qingweico.security.utils.SecurityUtils;
import cn.qingweico.util.CollUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Set;

/**
 * @author zqw
 * @date 2022/3/23
 */
@Slf4j
@Api(value = "系统用户登录验证", tags = "系统用户登录验证")
@RestController
public class SysLoginController extends BaseController {
    @Resource
    private SysLoginService loginService;

    @Resource
    private cn.qingweico.admin.ruoyi.system.service.ISysMenuService menuService;

    @Resource
    private cn.qingweico.admin.ruoyi.framework.web.service.SysPermissionService permissionService;


    @ApiOperation(value = "账户登陆", notes = "账户登陆", httpMethod = "POST")
    @PostMapping("/login")
    public Result login(@RequestBody LoginBody loginBody) {
        // 生成令牌
        String token = loginService.login(loginBody.getUsername(), loginBody.getPassword(), loginBody.getUuid());
        return Result.ok(Response.LOGIN_SUCCESS, token);
    }

    /**
     * 获取用户信息
     *
     * @return 用户信息
     */
    @ApiOperation(value = "获取当前登陆用户的信息", notes = "获取当前登陆用户的信息")
    @GetMapping("getInfo")
    public Result getInfo() {
        cn.qingweico.admin.ruoyi.common.core.domain.entity.SysUser user =
                cn.qingweico.admin.ruoyi.framework.web.service.AdminIdentity.current().getUser();
        // 角色集合
        Set<String> roles = permissionService.getRolePermission(user);
        // 权限集合
        Set<String> permissions = permissionService.getMenuPermission(user);
        HashMap<String, Object> result = new HashMap<>(CollUtils.mapSize(3));
        result.put("user", user);
        result.put("roles", roles);
        result.put("permissions", permissions);
        return Result.ok(result);
    }

    /**
     * 获取路由信息
     *
     * @return 路由信息
     */
    @ApiOperation(value = "获取路由信息", notes = "获取路由信息")
    @GetMapping("/admin/permission")
    public boolean hasPermission(@org.springframework.web.bind.annotation.RequestParam String permission) {
        Set<String> permissions =
                cn.qingweico.admin.ruoyi.framework.web.service.AdminIdentity.current().getPermissions();
        return permissions.contains("*:*:*") || permissions.contains(permission);
    }

    @GetMapping("/admin/permission/actor")
    public String permissionActor(@RequestParam String permission) {
        if (!hasPermission(permission)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return SecurityUtils.getUserId();
    }

    @GetMapping("getRouters")
    public Result getRouters() {
        Long userId = Long.valueOf(SecurityUtils.getUserId());
        List<cn.qingweico.admin.ruoyi.common.core.domain.entity.SysMenu> menus = menuService.selectMenuTreeByUserId(userId);
        return Result.ok(menuService.buildMenus(menus));
    }


}
