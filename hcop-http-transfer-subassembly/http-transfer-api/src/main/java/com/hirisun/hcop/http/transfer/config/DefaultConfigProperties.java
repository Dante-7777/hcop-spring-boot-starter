package com.hirisun.hcop.http.transfer.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * @author: baiMl
 * @title: DefaultConfigProperties
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/6/9 16:45
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties
@ConfigurationProperties(prefix = "spring.http.transfer.address")
@Data
public class DefaultConfigProperties {
    /**
     * 默认的远端地址，如果不配置，那么在每次调用的时候需要传入
     */
    private String defaultUrl;
}
