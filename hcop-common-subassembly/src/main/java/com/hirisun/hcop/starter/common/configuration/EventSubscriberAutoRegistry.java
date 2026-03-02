package com.hirisun.hcop.starter.common.configuration;

import com.hirisun.hcop.tools.notify.EventCenter;
import com.hirisun.hcop.tools.notify.subscriber.EventSubscriber;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;

/**
 * @author: baiMl
 * @title: EventSubscriberAutoRegistry
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/12/6 9:57 (星期二)
 */
@SuppressWarnings("rawtypes")
public class EventSubscriberAutoRegistry implements BeanPostProcessor {
    private Class<EventSubscriber> subscriberClass = EventSubscriber.class;

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (subscriberClass.isInstance(bean)) {
            EventCenter.registerSubscriber((EventSubscriber) bean, EventCenter.getPublisherFactory());
        }
        return bean;
    }
}
