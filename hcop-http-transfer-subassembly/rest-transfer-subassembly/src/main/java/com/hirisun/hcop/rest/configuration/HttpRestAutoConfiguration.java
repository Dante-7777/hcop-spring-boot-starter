package com.hirisun.hcop.rest.configuration;

import com.hirisun.hcop.http.transfer.api.HttpRemotingCall;
import com.hirisun.hcop.http.transfer.config.DefaultConfigProperties;
import com.hirisun.hcop.rest.call.RestRemotingCall;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * @author: baiMl
 * @title: HttpRestAutoConfiguration
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/6/10 13:43
 */
@Configuration
@ConditionalOnProperty(prefix = "spring.http.transfer.rest", value = "enable", havingValue = "true")
@ConditionalOnBean(RestTemplate.class)
@EnableConfigurationProperties({DefaultConfigProperties.class, HttpRestProperties.class})
public class HttpRestAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(HttpRemotingCall.class)
    @ConditionalOnBean(RestTemplate.class)
    public HttpRemotingCall httpRemotingCall(DefaultConfigProperties defaultConfigProperties, RestTemplate restTemplate) {
        return new RestRemotingCall(defaultConfigProperties, restTemplate);
    }


}
