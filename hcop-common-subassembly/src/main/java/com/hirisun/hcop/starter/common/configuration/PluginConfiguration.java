package com.hirisun.hcop.starter.common.configuration;

import com.hirisun.hcop.starter.common.plugin.*;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author: baiMl
 * @title: PluginConfiguration
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2023/12/28 9:08 (星期四)
 * @since V2.0
 */
@Configuration
@ConditionalOnProperty(prefix = "apm.plugin.config", value = "enable", havingValue = "true")
@EnableConfigurationProperties(PluginConfigProperties.class)
public class PluginConfiguration implements SmartInitializingSingleton {

    private final PluginConfigProperties properties;

    public PluginConfiguration(PluginConfigProperties properties) {
        this.properties = properties;
    }

    @Bean
    public AlertManagerConfig alertManagerConfig() {
        return this.properties.getAlertManager();
    }

    @Bean
    public ConsulConfig consulConfig() {
        return this.properties.getConsul();
    }

    @Bean(PluginBeanName.PROMETHEUS_CONFIG_NAME)
    public PrometheusConfig prometheusConfig() {
        return this.properties.getPrometheus();
    }

    @Bean(PluginBeanName.SENTRY_CONFIG_NAME)
    public SentryConfig sentryConfig() {
        return this.properties.getSentry();
    }

    @Bean((PluginBeanName.SKYWALKING_CONFIG_NAME))
    public SkywalkingConfig skywalkingConfig() {
        return this.properties.getSkywalking();
    }

    @Override
    public void afterSingletonsInstantiated() {
        System.out.println("apm plugin init ....");
    }

}
