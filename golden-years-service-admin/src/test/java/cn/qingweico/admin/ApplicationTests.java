package cn.qingweico.admin;

import cn.qingweico.admin.ruoyi.common.core.domain.entity.SysUser;
import cn.qingweico.admin.ruoyi.system.mapper.SysUserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * @author zqw
 * @date 2023/9/30
 */
@SpringBootTest
class ApplicationTests {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Test
    void selectAll() {
        assertNotNull(sysUserMapper.selectUserList(new SysUser()));
    }
}
