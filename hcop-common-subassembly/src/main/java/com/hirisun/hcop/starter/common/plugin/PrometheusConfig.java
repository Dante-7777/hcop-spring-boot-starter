package com.hirisun.hcop.starter.common.plugin;

/**
 * @author: baiMl
 * @title: PrometheusConfig
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2023/12/28 9:15 (星期四)
 * @since V2.0
 */
public class PrometheusConfig implements PluginSign{

    private String target;
    private Integer port;
    private String name;
    private String url;

    public String getTarget() {
        return target;
    }

    public void setTarget(String target) {
        this.target = target;
    }

    public Integer getPort() {
        return port;
    }

    public void setPort(Integer port) {
        this.port = port;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
