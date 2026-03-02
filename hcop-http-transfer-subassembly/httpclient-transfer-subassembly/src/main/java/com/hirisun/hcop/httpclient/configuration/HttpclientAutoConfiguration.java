package com.hirisun.hcop.httpclient.configuration;

import com.hirisun.hcop.http.transfer.api.HttpRemotingCall;
import com.hirisun.hcop.http.transfer.config.DefaultConfigProperties;
import com.hirisun.hcop.httpclient.call.HttpclientRemotingCall;
import org.apache.http.impl.nio.client.CloseableHttpAsyncClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author: baiMl
 * @title: HttpclientAutoConfiguration
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/6/10 11:28
 */
@Configuration
@ConditionalOnProperty(prefix = "spring.http.transfer.httpclient", value = "enable", havingValue = "true")
@ConditionalOnClass(CloseableHttpAsyncClient.class)
@EnableConfigurationProperties({DefaultConfigProperties.class, HttpClientConfigProperties.class})
public class HttpclientAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(HttpRemotingCall.class)
    public HttpRemotingCall httpRemotingCall(HttpClientConfigProperties httpConfigProperties, DefaultConfigProperties defaultConfigProperties) {
        return new HttpclientRemotingCall(defaultConfigProperties, httpConfigProperties);
    }

}
