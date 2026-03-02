package com.hirisun.hcop.starter.common.initializer;

import com.hirisun.hcop.tools.constant.ApmConstant;
import org.apache.commons.lang.StringUtils;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;

/**
 * @author: baiMl
 * @title: WorkflowEngineInitializer
 * @projectName: 海联可观测平台V3.0
 * @depart 软件事业部
 * @description:
 * @date: 2023/9/20 21:33(星期三)
 */
public abstract class EnvInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext>, Ordered {
    /**
     * 默认的workerCount
     * @return default
     */
    protected abstract int workerCount();
    @Override
    public void initialize(ConfigurableApplicationContext configurableApplicationContext) {
        ConfigurableEnvironment environment = configurableApplicationContext.getEnvironment();
        String workCount = environment.getProperty(ApmConstant.WORKER_COUNTS_NAME);
        if (StringUtils.isEmpty(workCount)) {
            System.setProperty(ApmConstant.WORKER_COUNTS_NAME, String.valueOf(workerCount()));
        } else {
            System.setProperty(ApmConstant.WORKER_COUNTS_NAME, workCount);
        }
        String flushChunk = environment.getProperty(ApmConstant.FLUSH_COUNT_NAME);
        if (StringUtils.isNotEmpty(flushChunk)) {
            System.setProperty(ApmConstant.FLUSH_COUNT_NAME, flushChunk);
        }
        String slowInvokerTimeMillis = environment.getProperty(ApmConstant.SLOW_INVOKER_TIME_MILLIS);
        if (StringUtils.isNotEmpty(slowInvokerTimeMillis)) {
            System.setProperty(ApmConstant.SLOW_INVOKER_TIME_MILLIS, slowInvokerTimeMillis);
        }
        String queueEmptySleepTimeMillis = environment.getProperty(ApmConstant.QUEUE_EMPTY_SLEEP_TIME_MILLIS);
        if (StringUtils.isNotEmpty(queueEmptySleepTimeMillis)) {
            System.setProperty(ApmConstant.QUEUE_EMPTY_SLEEP_TIME_MILLIS, queueEmptySleepTimeMillis);
        }
        String queueMaxEmptyCounter = environment.getProperty(ApmConstant.QUEUE_MAX_EMPTY_COUNTER);
        if (StringUtils.isNotEmpty(queueMaxEmptyCounter)) {
            System.setProperty(ApmConstant.QUEUE_MAX_EMPTY_COUNTER, queueMaxEmptyCounter);
        }
    }

    //需要等待nacos拉取配置以后才能执行
    //Ordered.HIGHEST_PRECEDENCE + 10 是nacos PropertySourceBootstrapConfiguration 配置加载的order
    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}
