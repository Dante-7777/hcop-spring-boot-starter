package com.hirisun.hcop.starter.mongo.annotation;

import org.springframework.stereotype.Component;

import java.lang.annotation.*;

/**
 * @author: baiMl
 * @title: ExistsDoc
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description: 是否存在文档
 * @date: 2022/9/23 9:17 (星期五)
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface ExistsDoc {

    String query();

    String collection() default "";

    Class<?> collectionClass() default Void.class;

}
