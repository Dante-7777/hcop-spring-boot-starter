package com.hirisun.hcop.starter.mongo.annotation;

import org.springframework.stereotype.Component;

import java.lang.annotation.*;

/**
 * 查询单条数据
 *
 * @author baiML
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface QueryOne {
    /**
     * DSL
     * 删除时查询语句，也就是原生的json查询语句
     * 用法example：{id:1,name:'xxx'}
     * 需要注意的是如果进行参数传递的时候参考mybatis的传递方式通过}“#{参数名称}“
     * 但是使用了“#{参数名称}”的时候，在放入入参中，如果是基本类型包括string时需要通过@QueryParam(“参数名称”)来指定,例如：
     *
     * @return 返回原生json查询语句
     * @Remove(value = "{id:#{id}}", collectionClass = User.class)
     * void removeUse(@QueryParam("id") long id);
     * 需要注意的是，如果参数类型是Map或者实体对象时，可不用@QueryParam进行配置
     * 如：
     * @QueryMulti("{age:{$gte:#{age}}}") List<User> queryUserByObject(User user)
     * or
     * @QueryMulti("{age:{$gte:#{age}}}") List<User> queryUserByObject(Map<String,Object> user)
     */
    String value();

    /**
     * 包含的字段
     *
     * @return 当只需要返回某些字段的时候使用
     */
    String[] includeFields() default {};

    /**
     * 排除的字段
     *
     * @return 当需要排除某些字段的时候使用
     */
    String[] excludeFields() default {};

    /**
     * 查询到删除文档返回
     * @return 默认为false
     */
    boolean findAndRemove() default false;

    /**
     * 查询到替换
     * todo 待实现
     * @return 默认false
     */
    boolean findAndReplace() default false;

    /**
     * 查询到修改
     * todo 待实现
     * @return 默认false
     */
    boolean findAndModify() default false;
}
