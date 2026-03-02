package com.hirisun.hcop.starter.mongo.annotation;


import java.lang.annotation.*;

/**
 * @author: baiMl
 * @title: AddToSet
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/9/23 9:40 (星期五)
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ComplexUpdate {
    String value();
    /**
     * 匹配如果没有匹配到是否插入
     *
     * @return true-代表没有匹配到就插入 false-代表没有匹配到就不更新
     */
    boolean upsert() default false;

    /**
     * 表示匹配到多条是否批量更新
     *
     * @return true-代表可以更新多条 false-只更新匹配的第一条数据
     */
    boolean multi() default false;
}
