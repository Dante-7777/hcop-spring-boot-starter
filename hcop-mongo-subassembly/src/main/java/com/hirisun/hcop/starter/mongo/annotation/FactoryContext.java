package com.hirisun.hcop.starter.mongo.annotation;

import org.springframework.data.mongodb.core.MongoTemplate;

/**
 * @author: baiMl
 * @title: FactoryContext
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 9/16/2022 10:29 AM(Friday)
 */
public class FactoryContext<T> {
    private final Class<T> type;
    private final Class<?> genericClass;
    private final MongoTemplate mongoTemplate;

    public FactoryContext(Class<T> type, Class<?> genericClass, MongoTemplate mongoTemplate) {
        this.type = type;
        this.genericClass = genericClass;
        this.mongoTemplate = mongoTemplate;
    }

    public Class<T> getType() {
        return type;
    }

    public MongoTemplate getMongoTemplate() {
        return mongoTemplate;
    }

    public Class<?> getGenericClass() {
        return genericClass;
    }
}
