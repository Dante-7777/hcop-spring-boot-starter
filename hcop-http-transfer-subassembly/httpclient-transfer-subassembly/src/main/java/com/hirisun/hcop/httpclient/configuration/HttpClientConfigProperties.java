package com.hirisun.hcop.httpclient.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * @author: baiMl
 * @title: HttpClientConfigProperties
 * @projectName: 统一中心
 * @depart 软件事业部
 * @description:
 * @date: 2022/2/21 12:26
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties
@ConfigurationProperties(prefix = "spring.http.transfer.httpclient")
@Data
public class HttpClientConfigProperties {

    /**
     * 是否启用okhttp
     */
    private boolean enable;

    /**
     * 设置等待数据超时时间
     */
    private Integer socketTimeout = 3000;
    /**
     * 连接超时
     */
    private Integer connectTimeout = 3000;
    /**
     * 连接池最大连接数
     */
    private Integer poolSize = Runtime.getRuntime().availableProcessors();
    /**
     * 每个主机最大的并发数
     */
    private Integer maxPerRoute = 4000;
    /**
     * 最大连接数
     */
    private Integer maxConnect = 1000;

}
