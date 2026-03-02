package com.hirisun.hcop.starter.common.plugin;

/**
 * @author: baiMl
 * @title: SkywalkingConfig
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2023/12/28 9:14 (星期四)
 * @since V2.0
 */
public class SkywalkingConfig implements PluginSign{

    private String ipAddr;
    private Integer port;
    private String id;
    private String name;
    private String url;

    public String getIpAddr() {
        return ipAddr;
    }

    public void setIpAddr(String ipAddr) {
        this.ipAddr = ipAddr;
    }

    public Integer getPort() {
        return port;
    }

    public void setPort(Integer port) {
        this.port = port;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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
