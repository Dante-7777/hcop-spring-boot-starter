package com.hirisun.hcop.starter.mongo.annotation.context;

import com.hirisun.hcop.starter.mongo.annotation.FactoryContext;
import com.hirisun.hcop.starter.mongo.annotation.MongoParam;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.lang.annotation.Annotation;
import java.lang.reflect.*;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author: baiMl
 * @title: AbstractMethodProcessor
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/9/20 10:07 (星期二)
 */
public abstract class AbstractMethodProcessor<A extends Annotation> implements MethodProcessor<A> {
    private static Pattern pattern;

    static {
        pattern = Pattern.compile("\\#\\{(.*?)\\}");
    }

    protected abstract Object doProcessor(Method method, Object[] args, AnnotationContext<A>
            context) throws Exception;


    @Override
    public Object processor(Method method, Object[] args, FactoryContext<?> context,
                            Class<? extends Annotation> annotationClass) throws Exception {
        Annotation methodAnnotation = method.getAnnotation(annotationClass);
        if (methodAnnotation.annotationType() == annotation()) {
            A annotation = (A) method.getAnnotation(annotationClass);
            return doProcessor(method, args, new AnnotationContext<>(context, annotation));
        }
        return null;
    }

    protected String dealSql(String sql, Method method, Object[] args) throws IllegalAccessException {
        if (StringUtils.isEmpty(sql)) {
            return "";
        }
        Map<String, Object> params = new HashMap<>();
        if (args == null || args.length == 0) {
            return sql;
        }
        Parameter[] parameters = method.getParameters();
        if (parameters == null || parameters.length == 0) {
            return sql;
        }
        extractParams(args, params, parameters);
        if (params.isEmpty()) {
            return sql;
        }
        return elSql(sql, params);
    }
    protected  void updateValue(Update update, Object arg, String name) {
        if (arg.getClass().isArray()) {
            Object[] data = (Object[]) arg;
            update.addToSet(name).each(data);
        } else if (arg instanceof List) {
            List<?> data = (List<?>) arg;
            update.addToSet(name).each(data);
        } else {
            update.set(name, arg);
        }
    }
    protected void extractParams(Object[] args, Map<String, Object> params, Parameter[] parameters) throws IllegalAccessException {
        for (int i = 0; i < parameters.length; i++) {
            Object arg = args[i];
            Parameter parameter = parameters[i];
            if(arg == null || parameter == null){
                continue;
            }
            MongoParam param = parameter.getAnnotation(MongoParam.class);
            if (param != null) {
                params.put(param.value(), arg);
            } else {
                Class<?> type = parameter.getType();
                queryParamsConfig(params, arg, type);
            }
        }
    }

    protected void queryParamsConfig(Map<String, Object> params, Object arg, Class<?> type) throws IllegalAccessException {
        if (type.isAssignableFrom(Map.class) && arg instanceof Map) {
            Map<String, Object> mapValue = (Map<String, Object>) arg;
            params.putAll(mapValue);
        } else {
            for (Field field : type.getDeclaredFields()) {
                boolean accessible = field.isAccessible();
                field.setAccessible(true);
                Object targetValue = field.get(arg);
                params.put(field.getName(), targetValue == null ? "" : targetValue);
                field.setAccessible(accessible);
            }
        }
    }
    protected Type getGenericMethodReturnType(Method method) {
        Type clazz = null;
        Type type = method.getGenericReturnType();
        if (type instanceof ParameterizedType) {
            ParameterizedType parameterizedType = (ParameterizedType) type;
            Type[] typeArguments = parameterizedType.getActualTypeArguments();
            clazz = typeArguments[0];
        }
        return clazz;
    }
    protected String elSql(String sql, Map<String, Object> params) {
        String targetSql = sql;
        Matcher matcher = pattern.matcher(sql);
        while (matcher.find()) {
            String express = matcher.group();
            if (StringUtils.hasText(express)) {
                String key = matcher.group(1);
                Object value = params.get(key);
                if (value == null) {
                    throw new RuntimeException("参数异常，在DSL语句中指明的参数在参数传递过程中没有通过@MongoParam或者@UpdateParam指明");
                }
                if (value instanceof String) {
                    targetSql = targetSql.replace(express, "'" + value + "'");
                } else {
                    if (ObjectUtils.isArray(value)) {
                        Object[] array = (Object[]) value;
                        StringBuilder buffer = getArrayBuffer(array);
                        targetSql = targetSql.replace(express, buffer.toString());
                    } else if (value instanceof List) {
                        List<?> list = (List<?>) value;
                        Object[] array = list.toArray(new Object[0]);
                        StringBuilder buffer = getArrayBuffer(array);
                        targetSql = targetSql.replace(express, buffer.toString());
                    } else {
                        targetSql = targetSql.replace(express, value.toString());
                    }
                }
            }
        }
        return targetSql;
    }

    private static StringBuilder getArrayBuffer(Object[] array) {
        StringBuilder buffer = new StringBuilder();
        buffer.append("[");
        if (array instanceof String[]) {
            for (Object obj : array) {
                buffer.append("'").append(obj.toString()).append("'").append(",");
            }
        } else {
            for (Object obj : array) {
                buffer.append(obj.toString()).append(",");
            }
        }
        buffer.delete(buffer.length() - 1, buffer.length());
        buffer.append("]");
        return buffer;
    }

    protected void fieldQuery(Query query, String[] includeFields, String[] excludeFields) {
        if (includeFields != null && includeFields.length > 0) {
            for (String field : includeFields) {
                query.fields().include(field);
            }
        }
        if (excludeFields != null && excludeFields.length > 0) {
            for (String field : excludeFields) {
                query.fields().exclude(field);
            }
        }
    }
    protected void mapToUpdate(Update update, Map<String, Object> arg) {
        Map<String, Object> mapValue = arg;
        for (Map.Entry<String, Object> entry : mapValue.entrySet()) {
            Object val = entry.getValue();
            if (val != null) {
                updateValue(update, val, entry.getKey());
            }
        }
    }
    protected void fieldToUpdate(Update update, Object arg, Class<?> type) {
        for (Field field : type.getDeclaredFields()) {
            boolean accessible = field.isAccessible();
            field.setAccessible(true);
            if (field.isAnnotationPresent(Id.class)) {
                continue;
            }
            Object targetValue;
            try {
                targetValue = field.get(arg);
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
            if (targetValue != null) {
                updateValue(update, targetValue, field.getName());
            }
            field.setAccessible(accessible);
        }
    }
    protected boolean isBasicType(Class<?> clz) {
        if (clz == String.class) {
            return true;
        }
        if (Date.class.isAssignableFrom(clz) || Integer.class.isAssignableFrom(clz) || Double.class.isAssignableFrom(clz) || Float.class.isAssignableFrom(clz) ||
                Boolean.class.isAssignableFrom(clz) || Byte.class.isAssignableFrom(clz) || Long.class.isAssignableFrom(clz) ||
                Long.class.isAssignableFrom(clz) || Short.class.isAssignableFrom(clz) || Character.class.isAssignableFrom(clz)
        ) {
            return true;
        }
        if (clz == int.class || clz == double.class || clz == float.class || clz == boolean.class
                || clz == byte.class || clz == long.class || clz == short.class || clz == char.class) {
            return true;
        }
        return false;
    }

}
