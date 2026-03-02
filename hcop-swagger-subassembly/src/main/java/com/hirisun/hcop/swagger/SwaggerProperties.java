package com.hirisun.hcop.swagger;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * @author: baiMl
 * @title: SwaggerProperties
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/5/19 9:53
 */
@ConfigurationProperties(prefix = "spring.swagger")
public class SwaggerProperties {
    private String title;

    private String description;

    private String version;

    private List<String> packages;

    private boolean enable;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public boolean isEnable() {
        return enable;
    }

    public void setEnable(boolean enable) {
        this.enable = enable;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public List<String> getPackages() {
        return packages;
    }

    public void setPackages(List<String> packages) {
        this.packages = packages;
    }
}
