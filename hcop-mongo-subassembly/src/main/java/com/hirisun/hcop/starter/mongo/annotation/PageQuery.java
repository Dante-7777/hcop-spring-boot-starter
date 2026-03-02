package com.hirisun.hcop.starter.mongo.annotation;

import org.springframework.stereotype.Component;

import java.lang.annotation.*;

/**
 * @author: baiMl
 * @title: PageQuery
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description: 分页 方法的第一个参数必须为Paging
 * @date: 2022/9/21 9:15 (星期三)
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface PageQuery {
    /**
     * 分页条件
     *
     * @return 返回分页条件json查询文档
     */
    String query() default "";


    int pageNo() default 0;

    int pageSize() default 20;
    /**
     * 包含的字段
     * @return 当只需要返回某些字段的时候使用
     */
    String[] includeFields() default {};

    /**
     * 排除的字段
     * @return 当需要排除某些字段的时候使用
     */
    String []excludeFields() default {};

}
