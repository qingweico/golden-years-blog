package cn.qingweico.admin.config;

import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.AnnotationBeanNameGenerator;

public class AdminBeanNameGenerator extends AnnotationBeanNameGenerator {
    @Override
    protected String buildDefaultBeanName(BeanDefinition definition) {
        String name = definition.getBeanClassName();
        if (name != null && name.startsWith("cn.qingweico.admin.ruoyi.")) {
            return name;
        }
        return super.buildDefaultBeanName(definition);
    }
}
