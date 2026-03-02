package com.hirisun.hcop.starter.mongo.annotation;

import org.springframework.stereotype.Component;

import java.lang.annotation.*;

/**
 * 删除文档
 *
 * @author baiML
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface Remove {
    /**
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
     * @QueryMulti("{age:{$gte:#{age}}}")
     * List<User> queryUserByObject(User user)
     * or
     * @QueryMulti("{age:{$gte:#{age}}}") List<User> queryUserByObject(Map<String,Object> user)
     */
    String value();

    /**
     * 要删除的文档名称，可以不传入，如果不传入，系统自动获取对应的文档名称
     *
     * @return 返回文档名称
     */
    String collectionName() default "";

    /**
     * 文档所在的实体class
     *
     * @return 返回文档所在的实体class
     */
    Class<?> collectionClass() default Void.class;
}
