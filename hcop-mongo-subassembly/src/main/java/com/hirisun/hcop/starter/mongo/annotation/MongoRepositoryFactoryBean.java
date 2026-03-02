package com.hirisun.hcop.starter.mongo.annotation;

import org.springframework.beans.factory.FactoryBean;
import org.springframework.core.io.ResourceLoader;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.lang.reflect.Proxy;

/**
 * @author: baiMl
 * @title: MongoRepositoryFactoryBean
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 9/16/2022 9:45 AM(Friday)
 */
public class MongoRepositoryFactoryBean<T> implements FactoryBean<T> {

    private Class<T> type;
    private Class<?> targetGeneric;
    private MongoTemplate mongoTemplate;
    private final ResourceLoader resourceLoader;

    public MongoRepositoryFactoryBean(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    @Override
    public T getObject() throws Exception {
        MongoProxy<T> proxy = new MongoProxy<T>(new FactoryContext<>(type, targetGeneric, mongoTemplate));
        return (T) Proxy.newProxyInstance(resourceLoader.getClassLoader(), new Class<?>[]{type}, proxy);
    }

    @Override
    public Class<T> getObjectType() {
        return type;
    }

    public Class<T> getType() {
        return type;
    }

    public void setType(Class<T> type) {
        this.type = type;
    }

    public MongoTemplate getMongoTemplate() {
        return mongoTemplate;
    }

    public Class<?> getTargetGeneric() {
        return targetGeneric;
    }

    public void setTargetGeneric(Class<?> targetGeneric) {
        this.targetGeneric = targetGeneric;
    }

    public void setMongoTemplate(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }
}
