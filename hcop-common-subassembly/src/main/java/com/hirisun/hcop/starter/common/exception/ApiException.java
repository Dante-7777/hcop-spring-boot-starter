package com.hirisun.hcop.starter.common.exception;



import com.hirisun.hcop.api.exception.CommonErrorEnum;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * controller exception annotation
 */
@Retention(RUNTIME)
@Target(METHOD)
public @interface ApiException {
    CommonErrorEnum value();
}
