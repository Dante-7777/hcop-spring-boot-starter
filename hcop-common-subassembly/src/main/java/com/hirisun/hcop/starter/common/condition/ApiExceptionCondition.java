package com.hirisun.hcop.starter.common.condition;

import org.apache.commons.lang.StringUtils;
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.env.Environment;
import org.springframework.core.type.AnnotatedTypeMetadata;

/**
 * @author: baiMl
 * @title: ApiExceptionCondition
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/5/19 15:51
 */
public class ApiExceptionCondition implements Condition {
    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
        Environment environment = context.getEnvironment();
        String advice = environment.getProperty("api.exception.advice");
        if(StringUtils.isEmpty(advice)){
            return true;
        }
        if(!Boolean.parseBoolean(advice)){
            return false;
        }
        return true;
    }
}