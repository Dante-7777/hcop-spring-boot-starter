package com.hirisun.hcop.starter.common.plugin;

/**
 * @author: baiMl
 * @title: ConsulConfig
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2023/12/28 9:13 (星期四)
 * @since V2.0
 */
public class ConsulConfig implements PluginSign{

    private String url;
    private String prometheusUrl;

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getPrometheusUrl() {
        return prometheusUrl;
    }

    public void setPrometheusUrl(String prometheusUrl) {
        this.prometheusUrl = prometheusUrl;
    }
}
