package com.hirisun.hcop.starter.mongo.annotation.context;



import com.hirisun.hcop.starter.mongo.annotation.FactoryContext;

import java.lang.annotation.Annotation;

/**
 * @author: baiMl
 * @title: AnnotationContext
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/9/20 10:13 (星期二)
 */
public class AnnotationContext<A extends Annotation> {

    private final FactoryContext<?> factoryContext;
    private final A annotation;

    public AnnotationContext(FactoryContext<?> factoryContext, A annotation) {
        this.factoryContext = factoryContext;
        this.annotation = annotation;
    }

    public FactoryContext<?> getFactoryContext() {
        return factoryContext;
    }

    public A getAnnotation() {
        return annotation;
    }
}
