package com.hirisun.hcop.starter.mongo.annotation.context;

import com.hirisun.hcop.starter.mongo.annotation.QueryOne;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.BasicQuery;

import java.lang.reflect.Method;

/**
 * @author: baiMl
 * @title: QueryOneMethodProcessor
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/9/20 9:22 (星期二)
 */
public class QueryOneMethodProcessor extends AbstractMethodProcessor<QueryOne> {

    @Override
    public Class<QueryOne> annotation() {
        return QueryOne.class;
    }

    @Override
    protected Object doProcessor(Method method, Object[] args, AnnotationContext<QueryOne> context) throws Exception {
        QueryOne queryOne = context.getAnnotation();
        String value = queryOne.value();
        BasicQuery query = new BasicQuery(dealSql(value, method, args));
        fieldQuery(query, queryOne.includeFields(), queryOne.excludeFields());
        MongoTemplate mongoTemplate = context.getFactoryContext().getMongoTemplate();
        Class<?> returnType = method.getReturnType();
        if (queryOne.findAndRemove()) {
            return mongoTemplate.findAndRemove(query, returnType);
        }
        return mongoTemplate.findOne(query, method.getReturnType());
    }
}
