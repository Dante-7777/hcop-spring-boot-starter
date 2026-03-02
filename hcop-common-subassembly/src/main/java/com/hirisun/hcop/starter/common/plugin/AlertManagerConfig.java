package com.hirisun.hcop.starter.common.plugin;

/**
 * @author: baiMl
 * @title: AlertManagerConfig
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2023/12/28 9:12 (星期四)
 * @since V2.0
 */
public class AlertManagerConfig implements PluginSign {

    private String url;

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
