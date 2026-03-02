package com.hirisun.hcop.starter.common.configuration;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;

/**
 * @author: baiMl
 * @title: ApiExceptionAdviceConfig
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/5/19 15:50
 */
@Configuration
@ConditionalOnProperty(prefix = "api.exception",value = "advice",havingValue = "true",matchIfMissing = true)
public class ApiExceptionAdviceConfig {
}
