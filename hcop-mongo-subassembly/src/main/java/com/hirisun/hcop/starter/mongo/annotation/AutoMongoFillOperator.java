package com.hirisun.hcop.starter.mongo.annotation;

import org.springframework.stereotype.Component;

import java.lang.annotation.*;

/**
 * 自动填充操作人信息
 *
 * @author baiMl
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface AutoMongoFillOperator {
    /**
     * 创建人字段
     *
     * @return 字段名称
     */
    String createUserField() default "caid";

    /**
     * 创建时间字段
     *
     * @return 字段名称
     */
    String createTimeField() default "ctime";

    /**
     * 更新人字段
     *
     * @return 字段名称
     */
    String updateUserField() default "uaid";

    /**
     * 更新时间字段
     *
     * @return 字段名称
     */
    String updateTimeField() default "utime";
}
