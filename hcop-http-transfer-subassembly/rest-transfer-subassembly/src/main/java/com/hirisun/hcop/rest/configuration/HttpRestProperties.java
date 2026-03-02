package com.hirisun.hcop.rest.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * @author: baiMl
 * @title: HttpRestProperties
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/6/10 13:46
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties
@ConfigurationProperties(prefix = "spring.http.transfer.rest")
@Data
public class HttpRestProperties {
    /**
     * 是否启用okhttpMETA-INF
     */
    private boolean enable;

}
