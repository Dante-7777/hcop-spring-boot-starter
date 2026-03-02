package com.hirisun.hcop.starter.mongo.annotation;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.lang.annotation.*;

/**
 * @author: baiMl
 * @title: MongoSort
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/10/9 14:55 (星期日)
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface MongoSort {

    String[] value();
    Sort.Direction direction() default Sort.Direction.DESC;
}
