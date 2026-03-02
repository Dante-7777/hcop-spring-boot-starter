package com.hirisun.hcop.starter.mongo.annotation.context;



import com.hirisun.hcop.starter.mongo.annotation.FactoryContext;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;

/**
 * @author: baiMl
 * @title: MethodProcessor
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description: 方法处理器
 * @date: 2022/9/20 9:15 (星期二)
 */
public interface MethodProcessor<A extends Annotation> {


    Class<A> annotation();

    Object processor(Method method, Object[] args, FactoryContext<?> context,
                     Class<? extends Annotation> annotationClass) throws Exception;

}
