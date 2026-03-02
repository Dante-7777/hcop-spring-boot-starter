package com.hirisun.hcop.starter.common.configuration;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.EnvironmentAware;
import org.springframework.context.support.AbstractApplicationContext;
import org.springframework.core.env.Environment;

/**
 * @author: baiMl
 * @title: SpringApplicationContext
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/5/19 15:49
 */
public class SpringApplicationContext implements ApplicationContextAware, EnvironmentAware {


    private static ApplicationContext applicationContext;

    private static Environment environment;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        SpringApplicationContext.applicationContext = applicationContext;
    }

    /**
     * Close this application context, destroying all beans in its bean factory.
     */
    public void close() {
        ((AbstractApplicationContext) applicationContext).close();
    }

    public static <T> T getBean(Class<T> requiredType) {
        return applicationContext.getBean(requiredType);
    }

    public static <T> T getBean(String beanName, Class<T> requiredType) {
        return applicationContext.getBean(beanName, requiredType);
    }

    public static String getEnvironmentValue(String key){
        return environment.getProperty(key);
    }

    public static String getSpringActive(){
        String[] activeProfiles = environment.getActiveProfiles();
        if(activeProfiles.length > 0){
            return String.format("%s:",activeProfiles[0]);
        }
        return "";
    }

    @Override
    public void setEnvironment(Environment environment) {
        SpringApplicationContext.environment = environment;
    }

    public static Environment getEnvironment() {
        return environment;
    }
}