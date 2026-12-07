package cn.qingweico.admin.service.impl;

import cn.qingweico.admin.ruoyi.common.core.domain.entity.SysUser;
import cn.qingweico.admin.ruoyi.system.service.ISysUserService;
import cn.qingweico.security.entity.LoginUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 用户验证处理
 *
 * @author zqw
 * @data 2023-09-24
 */
@Slf4j
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Resource
    private ISysUserService systemUsers;

    @Resource
    private SysPasswordService passwordService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser account = systemUsers.selectUserByUserName(username);
        if (account == null || !"0".equals(account.getStatus()) || !"0".equals(account.getDelFlag())) {
            log.info("登录用户 : {} 不存在", username);
            throw new UsernameNotFoundException("登录用户 : " + username + " 不存在");
        }
        LoginUser loginUser = LoginUser.builder()
                .userId(account.getUserId().toString())
                .username(account.getUserName())
                .password(account.getPassword())
                .build();
        passwordService.validate(loginUser);
        return loginUser;
    }
}
