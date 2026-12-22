package cn.qingweico.admin.ruoyi.quartz.util;





import cn.qingweico.admin.ruoyi.common.utils.spring.SpringUtils;
import cn.qingweico.admin.ruoyi.quartz.domain.SysJob;

/**
 * 任务执行工具
 *
 * @author ruoyi
 */
public class JobInvokeUtil
{
    /**
     * 执行方法
     *
     * @param sysJob 系统任务
     */
    public static void invokeMethod(SysJob sysJob)
    {
        if (!ScheduleUtils.whiteList(sysJob.getInvokeTarget())) {
            throw new IllegalArgumentException("未知后台任务");
        }
        SpringUtils.<cn.qingweico.admin.config.AdminCacheTask>getBean("adminCacheTask").refresh();
    }
}
