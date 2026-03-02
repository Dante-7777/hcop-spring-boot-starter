package com.hirisun.hcop.starter.mongo.annotation;

import org.springframework.stereotype.Component;

import java.lang.annotation.*;

@Target({ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface UpdateParam {
    String value() default "";

    boolean isWholeSign() default false;

    boolean isAddToSetField() default false;

    boolean isPull() default false;

    String signField() default "";


    boolean isEntityUp() default false;
}
