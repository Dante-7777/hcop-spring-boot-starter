package com.hirisun.hcop.starter.mongo.annotation;

import org.springframework.stereotype.Component;

import java.lang.annotation.*;

@Target({ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface MongoParam {
    /**
     * 包含的参数名称，不仅仅是查询参数也可能包含更新数据项
     * @return
     */
    String value();

}
