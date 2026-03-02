package com.hirisun.hcop.starter.mongo.annotation.context;

import com.hirisun.hcop.starter.mongo.annotation.FactoryContext;
import com.hirisun.hcop.starter.mongo.annotation.NativeUpdate;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.BasicQuery;
import org.springframework.data.mongodb.core.query.BasicUpdate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * @author: baiMl
 * @title: NativeUpdateMethodProcessor
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/9/20 11:33 (星期二)
 */
public class NativeUpdateMethodProcessor extends AbstractMethodProcessor<NativeUpdate> {
    @Override
    protected Object doProcessor(Method method, Object[] args, AnnotationContext<NativeUpdate> context) throws Exception {
        NativeUpdate nativeUpdate = context.getAnnotation();
        String queryDsl = nativeUpdate.query();
        String updateDsl = nativeUpdate.update();
        boolean multi = nativeUpdate.multi();
        boolean upsert = nativeUpdate.upsert();
        if (args != null && args.length > 0) {
            Map<String, Object> params = new HashMap<>();
            extractParams(args, params, method.getParameters());
            queryDsl = elSql(queryDsl, params);
            updateDsl = elSql(updateDsl, params);
        }
        Update update = new BasicUpdate(updateDsl);
        Query query = new BasicQuery(queryDsl);
        FactoryContext<?> factoryContext = context.getFactoryContext();
        Class<?> genericClass = factoryContext.getGenericClass();
        MongoTemplate mongoTemplate = context.getFactoryContext().getMongoTemplate();
        if (upsert) {
            mongoTemplate.upsert(query, update, genericClass);
        } else {
            if (multi) {
                mongoTemplate.updateMulti(query, update, genericClass);
            } else {
                mongoTemplate.updateFirst(query, update, genericClass);
            }
        }
        return 1;
    }

    @Override
    public Class<NativeUpdate> annotation() {
        return NativeUpdate.class;
    }
}
