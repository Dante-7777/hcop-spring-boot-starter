package com.hirisun.hcop.starter.mongo.annotation;


import com.hirisun.hcop.starter.mongo.annotation.context.DelegateMethodProcessor;
import com.hirisun.hcop.starter.mongo.core.BaseMongoService;
import com.hirisun.hcop.starter.mongo.core.IBaseMongoRepository;

import java.lang.reflect.Method;

/**
 * @author: baiMl
 * @title: ProxyMethod
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 9/16/2022 10:07 AM(Friday)
 */
public class ProxyMethod<T> {
    private final FactoryContext<T> context;
    private final IBaseMongoRepository<Object, Object> mongoService;


    public ProxyMethod(FactoryContext<T> context) {
        this.context = context;
        Class<T> type = context.getType();
        Class<?>[] interfaces = type.getInterfaces();
        if (interfaces[0].isAssignableFrom(IBaseMongoRepository.class)) {
            this.mongoService = new BaseMongoService<Object, Object>() {
            };
            mongoService.setMongoTemplate(context.getMongoTemplate());
            mongoService.setTargetClass(context.getGenericClass());
        } else {
            throw new RuntimeException(type.getName() + " is error,mongodb repository type is error，" +
                    "all repository must implement IBaseMongoRepository");
        }
    }

    public Object execute(Method method, Object[] args) throws Exception {
        if (MethodNameCache.getInstance().isPublicMethod(method)) {
            return method.invoke(mongoService, args);
        } else {
            return DelegateMethodProcessor.getInstance().doExecute(method, args, context, mongoService);
        }

    }
}
