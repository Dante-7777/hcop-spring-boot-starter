package com.hirisun.hcop.okhttp.configuration;

import com.hirisun.hcop.http.transfer.api.HttpRemotingCall;
import com.hirisun.hcop.http.transfer.config.DefaultConfigProperties;
import com.hirisun.hcop.okhttp.call.OkHttpRemotingCall;
import okhttp3.OkHttpClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author: baiMl
 * @title: OkHttpAutoConfiguration
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/6/9 16:33
 */
@Configuration
@ConditionalOnProperty(prefix = "spring.http.transfer.okhttp", value = "enable", havingValue = "true")
@ConditionalOnClass(OkHttpClient.class)
@EnableConfigurationProperties({DefaultConfigProperties.class,OkHttpConfigProperties.class})
public class OkHttpAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(HttpRemotingCall.class)
    public HttpRemotingCall httpRemotingCall(OkHttpConfigProperties httpConfigProperties,DefaultConfigProperties defaultConfigProperties) {
        return new OkHttpRemotingCall(httpConfigProperties,defaultConfigProperties);
    }
}
