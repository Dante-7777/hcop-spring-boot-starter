package com.hirisun.hcop.starter.common.configuration;

import com.hirisun.hcop.api.listener.EventListener;
import com.hirisun.hcop.api.listener.ListenerHandler;
import com.hirisun.hcop.starter.common.condition.ApiExceptionCondition;
import com.hirisun.hcop.starter.common.exception.ApiExceptionHandler;
import com.hirisun.hcop.starter.common.idwork.SnowflakeIdWorker;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import java.util.List;

/**
 * @author: baiMl
 * @title: CommonAutoConfiguration
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/5/19 15:50
 */
@Configuration
@Import({ApiExceptionAdviceConfig.class,EventSubscriberAutoRegistry.class})
public class CommonAutoConfiguration {

    @Bean
    @Conditional(ApiExceptionCondition.class)
    @ConditionalOnBean(ApiExceptionAdviceConfig.class)
    public ApiExceptionHandler apiExceptionHandler() {
        return new ApiExceptionHandler();
    }

    @Bean
    @ConditionalOnBean(ListenerHandler.class)
    public EventListener eventListener(List<ListenerHandler<? extends ApplicationEvent>> listenerHandlers){
        return new EventListener(listenerHandlers);
    }

    @Bean
    public SpringApplicationContext springApplicationContext() {
        return new SpringApplicationContext();
    }

    @Bean
    public SnowflakeIdWorker idWorker(){
        return new SnowflakeIdWorker();
    }
}
