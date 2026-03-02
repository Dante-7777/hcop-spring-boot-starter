package com.hirisun.hcop.starter.mybatis.plugins;

import com.hirisun.hcop.starter.mybatis.annotation.AutoFillOperator;
import com.hirisun.hcop.starter.mybatis.utils.ExecutorPluginUtils;
import org.apache.ibatis.binding.MapperMethod;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Date;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * @author: baiMl
 * @title: AutoFillOperaInfoPlugin
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/6/8 14:48
 */
@Intercepts(@Signature(
        type = Executor.class,
        method = "update",
        args = {MappedStatement.class, Object.class}

))
public class AutoFillOperaInfoPlugin implements Interceptor {
    private final Logger logger = LoggerFactory.getLogger(AutoFillOperaInfoPlugin.class);

    private final String INSERT_FLAG = "insert";

    private final String UPDATE_FLAG = "update";

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        Object[] args = invocation.getArgs();
        if (args == null || args.length == 0) {
            return invocation.proceed();
        }
        try {
            Object parameterObject = args[1];
            if (parameterObject instanceof MapperMethod.ParamMap) {
                MapperMethod.ParamMap map = (MapperMethod.ParamMap) parameterObject;
                for (Object key : map.keySet()) {
                    Object value = map.get(key);
                    if (value instanceof Collection) {
                        Collection<?> collection = (Collection) value;
                        for (Object item : collection) {
                            singleFill(invocation, item);
                        }
                    } else {
                        singleFill(invocation, value);
                    }
                }
            } else {
                singleFill(invocation, parameterObject);
            }
        } catch (Exception e) {
            e.printStackTrace();
            logger.error(e.getMessage());
        }
        return invocation.proceed();
    }

    private void singleFill(Invocation invocation, Object parameterObject) throws NoSuchFieldException {
        Class<?> objectClass = parameterObject.getClass();
        if (!isAutoFillPresent(objectClass)) {
            return;
        }
        String sql = ExecutorPluginUtils.getSqlByInvocation(invocation);
        sql = sql.toLowerCase(Locale.ROOT);
        AutoFillOperator fill = objectClass.getAnnotation(AutoFillOperator.class);
        //M1 自动填充更新人、更新时间的值获取
        if (sql.startsWith(INSERT_FLAG)) {
            autoFill(objectClass.getDeclaredField(fill.createTimeField()), parameterObject, new Date());
            autoFill(objectClass.getDeclaredField(fill.createUserField()), parameterObject, "暂定");
        }
        if (sql.startsWith(UPDATE_FLAG)) {
            autoFill(objectClass.getDeclaredField(fill.updateTimeField()), parameterObject, new Date());
            autoFill(objectClass.getDeclaredField(fill.updateUserField()), parameterObject, "暂定");
        }
    }

    private void autoFill(Field declareField, Object entity, Object value) {
        fill(declareField, field -> {
            try {
                field.set(entity, value);
            } catch (IllegalAccessException e) {
                e.printStackTrace();
                logger.error(e.getMessage());
            }
        });
    }

    private void fill(Field field, Consumer<Field> fieldConsumer) {
        boolean accessible = field.isAccessible();
        field.setAccessible(true);
        fieldConsumer.accept(field);
        field.setAccessible(accessible);
    }


    private boolean isAutoFillPresent(Class<?> aClass) {
        return aClass.isAnnotationPresent(AutoFillOperator.class);

    }

}
