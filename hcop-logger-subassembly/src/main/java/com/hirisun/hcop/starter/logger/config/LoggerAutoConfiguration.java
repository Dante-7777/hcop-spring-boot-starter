package com.hirisun.hcop.starter.logger.config;

import com.hirisun.hcop.starter.logger.api.ApmLogger;
import com.hirisun.hcop.starter.logger.api.impl.ApmLogImpl;
import org.slf4j.MDC;
import org.springframework.context.EnvironmentAware;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

/**
 * @author: baiMl
 * @title: LoggerAutoConfiguration
 * @projectName: 海联APM应用性能监控系统V1.0-RELEASE
 * @depart 软件事业部
 * @description:
 * @date: 2022/6/17 17:40
 */
@Configuration
public class LoggerAutoConfiguration implements EnvironmentAware {
    @Bean
    public LoggerConfig loggerConfig() {
        return new LoggerConfig();
    }

    @Bean
    public ApmLogger apmLogger() {
        return new ApmLogImpl(loggerConfig());
    }

    @Override
    public void setEnvironment(Environment environment) {
        MDC.put("serverPort", environment.getProperty("server.port"));
        MDC.put("serverIp", loggerConfig().getServerAddress());
        MDC.put("moduleName", environment.getProperty("spring.application.name"));
    }
}
