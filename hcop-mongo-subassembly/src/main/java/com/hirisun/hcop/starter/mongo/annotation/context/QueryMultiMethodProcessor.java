package com.hirisun.hcop.starter.mongo.annotation.context;

import com.hirisun.hcop.starter.mongo.annotation.MongoSort;
import com.hirisun.hcop.starter.mongo.annotation.MongoSorts;
import com.hirisun.hcop.starter.mongo.annotation.QueryMulti;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.BasicQuery;
import org.springframework.data.mongodb.core.query.Query;

import java.lang.reflect.Method;
import java.lang.reflect.Type;

/**
 * @author: baiMl
 * @title: QueryMultiMethodProcessor
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/9/20 9:42 (星期二)
 */
public class QueryMultiMethodProcessor extends AbstractMethodProcessor<QueryMulti> {
    @Override
    public Class<QueryMulti> annotation() {
        return QueryMulti.class;
    }

    @Override
    protected Object doProcessor(Method method, Object[] args, AnnotationContext<QueryMulti> context) throws Exception {
        Type genericMethodReturnType = getGenericMethodReturnType(method);
        if (genericMethodReturnType == null) {
            throw new RuntimeException("多条数据查询时集合中必须要带一个实体泛型");
        }
        QueryMulti queryMulti = context.getAnnotation();
        String value = queryMulti.value();
        BasicQuery query = new BasicQuery(dealSql(value, method, args));
        fieldQuery(query, queryMulti.includeFields(), queryMulti.excludeFields());
        int limit = queryMulti.limit();
        int skip = queryMulti.skip();
        MongoTemplate mongoTemplate = context.getFactoryContext().getMongoTemplate();
        Class<?> returnType = (Class<?>) genericMethodReturnType;
        if (limit > 0 && skip > 0) {
            return mongoTemplate.find(sorts(method,query).limit(limit).skip(skip), returnType);
        }
        if (limit > 0 && skip == 0) {
            return mongoTemplate.find(sorts(method,query).limit(limit), returnType);
        }
        if (limit == 0 && skip > 0) {
            return mongoTemplate.find(sorts(method,query).skip(skip), returnType);
        }
        return mongoTemplate.find(sorts(method,query), returnType);
    }

    private Query sorts(Method method, Query query) {
        if (method.isAnnotationPresent(MongoSorts.class)) {
            MongoSorts sorts = method.getAnnotation(MongoSorts.class);
            for (MongoSort sort : sorts.sorts()) {
                query = query.with(Sort.by(sort.direction(), sort.value()));
            }
        }
        if (method.isAnnotationPresent(MongoSort.class)) {
            MongoSort sort = method.getAnnotation(MongoSort.class);
            query = query.with(Sort.by(sort.direction(), sort.value()));
        }
        return query;
    }
}
