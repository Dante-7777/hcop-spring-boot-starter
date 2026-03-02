package com.hirisun.hcop.starter.mongo.annotation.context;

import com.hirisun.hcop.starter.mongo.annotation.FactoryContext;
import com.hirisun.hcop.starter.mongo.annotation.Remove;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.BasicQuery;
import org.springframework.util.StringUtils;

import java.lang.reflect.Method;

/**
 * @author: baiMl
 * @title: RemoveMethodProcessor
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/9/20 11:01 (星期二)
 */
public class RemoveMethodProcessor extends AbstractMethodProcessor<Remove> {
    @Override
    protected Object doProcessor(Method method, Object[] args, AnnotationContext<Remove> context) throws Exception {
        Remove remove = context.getAnnotation();
        String collectionName = remove.collectionName();
        String value = remove.value();
        FactoryContext<?> factoryContext = context.getFactoryContext();
        MongoTemplate mongoTemplate = factoryContext.getMongoTemplate();
        if (StringUtils.hasText(collectionName)) {
            return mongoTemplate.remove(new BasicQuery(dealSql(value, method, args)), collectionName);
        }
        Class<?> collectionClass = remove.collectionClass();
        if (collectionClass == Void.class || collectionClass == null) {
            return mongoTemplate.remove(new BasicQuery(dealSql(value, method, args)), factoryContext.getGenericClass());
        }
        return mongoTemplate.remove(new BasicQuery(dealSql(value, method, args)), collectionClass);
    }

    @Override
    public Class<Remove> annotation() {
        return Remove.class;
    }
}
