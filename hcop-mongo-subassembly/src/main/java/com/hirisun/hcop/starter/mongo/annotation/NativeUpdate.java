package com.hirisun.hcop.starter.mongo.annotation;

import org.springframework.stereotype.Component;

import java.lang.annotation.*;

/**
 * @author: baiMl
 * @title: NativeUpdate
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description: 原始更新
 * @date: 2022/9/19 18:09 (星期一)
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface NativeUpdate {
    /**
     * 更新条件
     *
     * @return 返回更新条件
     */
    String query();

    /**
     * 更新语句
     *
     * @return 返回更新语句
     */
    String update();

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
