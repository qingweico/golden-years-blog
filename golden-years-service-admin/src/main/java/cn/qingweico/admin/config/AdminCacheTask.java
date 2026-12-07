package cn.qingweico.admin.config;

import cn.qingweico.admin.ruoyi.system.service.ISysConfigService;
import cn.qingweico.admin.ruoyi.system.service.ISysDictTypeService;
import org.springframework.stereotype.Component;

@Component("adminCacheTask")
public class AdminCacheTask {
    private final ISysConfigService configs;
    private final ISysDictTypeService dictionaries;

    public AdminCacheTask(ISysConfigService configs, ISysDictTypeService dictionaries) {
        this.configs = configs;
        this.dictionaries = dictionaries;
    }

    public void refresh() {
        configs.resetConfigCache();
        dictionaries.resetDictCache();
    }
}
