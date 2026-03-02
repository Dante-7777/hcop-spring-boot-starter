package com.hirisun.hcop.starter.mongo.annotation;

import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Component;

import java.lang.annotation.*;

/**
 * 开启mongodb资源仓库
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
@Import(MongoRepositoryRegistrar.class)
public @interface EnableMongoRepository {
    /**
     * 是否启用Mongodb的资源仓库扫描
     *
     * @return 默认为true，如果不想开启，设置enable为false
     */
    boolean enable() default true;

    /**
     * 扫描路径的填写，如果不设置默认使用启动类的包路径
     *
     * @return 返回扫描路径
     */
    String[] value() default {};

    /**
     * 基础的包扫描路径，和value()类似，可以设置基础的包路径
     *
     * @return 不填写默认就是注解所在的包路径
     */
    String[] basePackages() default {};

    /**
     * 可以设置包的Class
     *
     * @return 返回扫描class的集合
     */
    Class<?>[] basePackageClasses() default {};
}
