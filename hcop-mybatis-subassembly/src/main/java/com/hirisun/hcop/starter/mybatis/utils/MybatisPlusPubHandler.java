/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.hirisun.hcop.starter.mybatis.utils;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.springframework.util.StringUtils;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * @author: baiMl
 * @title: MybatisPlusPubHandler
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/5/19 15:50
 */
public class MybatisPlusPubHandler {
    private static final String igroreField = "serialVersionUID";

    private static final Function<Object, String> o2string = String::valueOf;

    private static final Function<Object, Integer> o2int = item -> Integer.parseInt(o2string.apply(item));

    private static final Function<Object, Double> o2double = item -> Double.parseDouble(o2string.apply(item));

    private static final Function<Object, Float> o2float = item -> Float.parseFloat(o2string.apply(item));

    private static final Function<Object, BigDecimal> o2big = item -> new BigDecimal(o2string.apply(item));

    private static final Function<Object, Long> o2long = item -> Long.parseLong(o2string.apply(item));

    private static final Function<Object, Byte> o2byte = item -> Byte.parseByte(o2string.apply(item));

    public static <T> void persistence(T entity, Serializable id, BaseMapper<T> baseMapper, Consumer<T>... consumers) {
        if (!StringUtils.isEmpty(id)) {
            T t = baseMapper.selectById(id);
            if (t != null) {
                baseMapper.updateById(entity);
            }
        } else {
            consumerHandler(entity, consumers);
            baseMapper.insert(entity);
        }
    }


    public static <T> T selectByEntity(T entity, BaseMapper<T> baseMapper, Class<? extends T> clzz, Consumer<T>... consumers) {
        try {
            consumerHandler(entity, consumers);
            return baseMapper.selectOne(getQueryWrapperByEntity(entity, clzz));
        } catch (Exception exception) {
            exception.printStackTrace();
        }
        return null;
    }

    public static <T> List<T> queryListByEntity(T entity, BaseMapper<T> baseMapper, Class<? extends T> clzz, Consumer<T>... consumers) {
        try {
            consumerHandler(entity, consumers);
            return baseMapper.selectList(getQueryWrapperByEntity(entity, clzz));
        } catch (Exception exception) {
            exception.printStackTrace();
        }
        return null;
    }

    private static <T> void consumerHandler(T entity, Consumer<T>... consumer) {
        if (consumer != null && consumer.length > 0) {
            Arrays.asList(consumer).forEach(i -> marge(entity, i));
        }
    }

    private static <T> void marge(T entity, Consumer<T> consumer) {
        consumer.accept(entity);
    }

    /**
     * 获取等值查询的Wrapper
     *
     * @param object
     * @param clzz
     * @param <T>
     * @return
     * @throws Exception
     */
    public static <T> QueryWrapper<T> getQueryWrapperByEntity(T object, Class<? extends T> clzz) throws Exception {

        if (object == null) {
            return null;
        }
        QueryWrapper<T> wrapper = new QueryWrapper<>();
        Field[] declaredFields = clzz.getDeclaredFields();
        for (Field field : declaredFields) {
            String name = field.getName();
            if (name.equals(igroreField)) {
                continue;
            }
            boolean accessible = field.isAccessible();
            field.setAccessible(true);
            Object o = field.get(object);
            Optional<?> optionalO = Optional.ofNullable(o);
            if (optionalO.isPresent()) {
                wrapperValue(field, optionalO, wrapper);
            }
            field.setAccessible(accessible);
        }
        return wrapper;
    }

    private static <T> void wrapperValue(Field field, Optional<?> optionalO, QueryWrapper<T> wrapper) {
        Class<?> fieldType = field.getType();
        Object o = optionalO.get();
        String fieldName = field.getName();
        if (fieldType.isAssignableFrom(String.class)) {
            String apply = o2string.apply(o);
            if (!StringUtils.isEmpty(apply)) {
                wrapper.eq(fieldName, apply);
            }
        } else if (fieldType.isAssignableFrom(Integer.class) || fieldType.equals(int.class)) {
            Integer value = o2int.apply(o);
            wrapper.eq(fieldName, value);
        } else if (fieldType.isAssignableFrom(Double.class) || fieldType.equals(double.class)) {
            Double value = o2double.apply(o);
            wrapper.eq(fieldName, value);
        } else if (fieldType.isAssignableFrom(Float.class) || fieldType.equals(float.class)) {
            Float value = o2float.apply(o);
            wrapper.eq(fieldName, value);
        } else if (fieldType.isAssignableFrom(BigDecimal.class)) {
            BigDecimal value = o2big.apply(o);
            wrapper.eq(fieldName, value);
        } else if (fieldType.isAssignableFrom(Long.class) || fieldType.equals(long.class)) {
            Long value = o2long.apply(o);
            wrapper.eq(fieldName, value);
        } else if (fieldType.isAssignableFrom(Byte.class) || fieldType.equals(byte.class)) {
            Byte value = o2byte.apply(o);
            wrapper.eq(fieldName, value);
        }
    }
}
