package com.hirisun.hcop.starter.kafka.config;

/**
 * @author: baiMl
 * @title: PluginMode
 * @projectName: 海联APM应用性能监控系统V2.0-RELEASE
 * @depart 软件事业部
 * @description:
 * @date: 2022/6/21 13:52
 */
public enum PluginMode {
    SKYWALKING("skywalking"), PROMETHEUS("prometheus"), SENTRY("sentry"), DERIVEDMETRIC("derivedMetric"), CONSUL("consul"), ALERTMANAGER("alertmanager");

    private final String pluginName;

    PluginMode(String pluginName) {
        this.pluginName = pluginName;
    }

    public String getPluginName() {
        return pluginName;
    }

    public boolean checkPluginName(String name) {
        return this.pluginName.equals(name);
    }
}
