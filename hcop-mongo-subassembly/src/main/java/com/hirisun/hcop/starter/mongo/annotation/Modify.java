package com.hirisun.hcop.starter.mongo.annotation;

import org.springframework.stereotype.Component;

import java.lang.annotation.*;

@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
@Deprecated
public @interface Modify {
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
     * @QueryMulti("{age:{$gte:#{age}}}") List<User> queryUserByObject(User user)
     * or
     * @QueryMulti("{age:{$gte:#{age}}}") List<User> queryUserByObject(Map<String,Object> user)
     */
    String value();

    /**
     * 请使用目标接口IBaseMongoRepository来更新，如果不能满足的情况下课使用该注解来进行更新
     * 当使用该注解来更新时，因为更新分为条件和更新数据项，所以系统需要知道你的条件是什么，所以queryName是包含
     * 的你的参数中按照@QueryParam是作为更新条件的，那些是作为更新的数据项，queryName是配合入参来进行的，也就是说你设置了
     * 多少个queryName,那么在入参中就需要多少个@QueryParam,和其他注解不同的是，这里的queryName包含了普通的基本类型和Map以及实体对象
     * 比如：
     *
     * @return
     * @Modify(value="{id:#{id},name:#{name}}",queryName=["id","name"],...) void update(@QueryParam("id")int id,@QueryParam("name")String name,....);
     * 或者
     * @Modify(value="{id:#{id},name:#{name}}",queryName=["dataParam"],...) void update(@QueryParam("dataParam")Map<String,Object>dataParam,....);
     * 这种情况，id和name就从dataParam中获取参数了
     * 或者实体的情况：
     * @Modify(value="{id:#{id},name:#{name}}",queryName=["entity"],...) void update(@QueryParam("entity")User user,....);
     * * 这种情况，id和name就从user中获取参数了
     */
    String[] queryName();

    /**
     * 更新的数据项，更新的数据项目前只支持Map、ENTITY、普通类型，和queryName一样，需要指定这个参数是更新的数据项
     *
     * @return 1、更新数据项为普通类型：
     * @Modify(value="{id:#{id},name:#{name}}",queryName=["id","name"],updateName=["address","age"]) void update(@QueryParam("id")int id,@QueryParam("name")String name,@QueryParam("address")String address,
     * @QueryParam("age)int age);
     * 上面的这个更新就代表通过id和name作为条件更新用户的地址和年龄
     * 2、更新数据项为map类型：
     * @Modify(value="{id:#{id},name:#{name}}",queryName=["dataParam"],updateName=["userMap"])
     * void update(@QueryParam("dataParam")Map<String,Object>dataParam,@QueryParam("userMap")User userMap);
     * 3、更新数据项为Entity类型：
     * @Modify(value="{id:#{id},name:#{name}}",queryName=["entity"],updateName=["user"]) void update(@QueryParam("entity")User user,@QueryParam("user")User user);
     * 需要注意的是上面的两个user是不同的user，一般不会这么用
     * 上面三种类型可以穿插使用
     */
    String[] updateName();
}
