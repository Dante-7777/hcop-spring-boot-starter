package com.hirisun.hcop.starter.mongo.annotation.context;

import com.hirisun.hcop.starter.mongo.annotation.ExistsDoc;
import com.hirisun.hcop.starter.mongo.annotation.FactoryContext;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.BasicQuery;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.util.StringUtils;

import java.lang.reflect.Method;

/**
 * @author: baiMl
 * @title: ExistsDocMethodProcessor
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/9/23 9:19 (星期五)
 */
public class ExistsDocMethodProcessor extends AbstractMethodProcessor<ExistsDoc> {
    @Override
    protected Boolean doProcessor(Method method, Object[] args, AnnotationContext<ExistsDoc> context) throws Exception {
        ExistsDoc annotation = context.getAnnotation();
        String collection = annotation.collection();
        Class<?> collectionClass = annotation.collectionClass();
        String query = annotation.query();
        if (StringUtils.isEmpty(query)) {
            throw new RuntimeException("@ExistsDoc注解的使用，DSL查询条件不能为空");
        }
        if (args != null && args.length > 0) {
            query = dealSql(query, method, args);
        }
        Query mQuery = new BasicQuery(query);
        FactoryContext<?> factoryContext = context.getFactoryContext();
        MongoTemplate mongoTemplate = factoryContext.getMongoTemplate();
        if (StringUtils.hasText(collection)) {
            return mongoTemplate.exists(mQuery, collection);
        }
        if (collectionClass != null && collectionClass != Void.class) {
            return mongoTemplate.exists(mQuery, collectionClass);
        }
        return mongoTemplate.exists(mQuery, factoryContext.getGenericClass());
    }

    @Override
    public Class<ExistsDoc> annotation() {
        return ExistsDoc.class;
    }
}
