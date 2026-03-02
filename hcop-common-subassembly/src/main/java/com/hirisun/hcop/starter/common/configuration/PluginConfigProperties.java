package com.hirisun.hcop.starter.common.configuration;

import com.hirisun.hcop.starter.common.plugin.*;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * @author: baiMl
 * @title: PluginConfigProperties
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2023/12/28 9:09 (星期四)
 * @since V2.0
 */
@EnableConfigurationProperties
@ConfigurationProperties(prefix = "apm.plugin.config")
public class PluginConfigProperties {

    private  boolean enable;

    private AlertManagerConfig alertManager;
    private ConsulConfig consul;
    private SkywalkingConfig skywalking;
    private PrometheusConfig prometheus;
    private SentryConfig sentry;

    public boolean isEnable() {
        return enable;
    }

    public void setEnable(boolean enable) {
        this.enable = enable;
    }

    public AlertManagerConfig getAlertManager() {
        return alertManager;
    }

    public void setAlertManager(AlertManagerConfig alertManager) {
        this.alertManager = alertManager;
    }

    public ConsulConfig getConsul() {
        return consul;
    }

    public void setConsul(ConsulConfig consul) {
        this.consul = consul;
    }

    public SkywalkingConfig getSkywalking() {
        return skywalking;
    }

    public void setSkywalking(SkywalkingConfig skywalking) {
        this.skywalking = skywalking;
    }

    public PrometheusConfig getPrometheus() {
        return prometheus;
    }

    public void setPrometheus(PrometheusConfig prometheus) {
        this.prometheus = prometheus;
    }

    public SentryConfig getSentry() {
        return sentry;
    }

    public void setSentry(SentryConfig sentry) {
        this.sentry = sentry;
    }
}
