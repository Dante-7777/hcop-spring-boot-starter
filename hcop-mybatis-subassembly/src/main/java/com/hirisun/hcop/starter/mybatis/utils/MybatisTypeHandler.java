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

import org.apache.ibatis.type.BaseTypeHandler;

/**
 * @author: baiMl
 * @title: MybatisTypeHandler
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/5/19 15:50
 */
public abstract class MybatisTypeHandler<T extends Enum<T>, R> extends BaseTypeHandler<T> {

    /**
     * 获取指定的匹配编码
     *
     * @param enumConstant 枚举对象
     * @return 返回枚举中的编码
     */
    protected abstract R getCode(T enumConstant);

    private final Class<T> enumClass;

    public MybatisTypeHandler(Class<T> enumClass) {
        this.enumClass = enumClass;
    }

    protected T convert(R code) {
        if (code != null) {
            for (T enumConstant : enumClass.getEnumConstants()) {
                if (getCode(enumConstant).equals(code)) {
                    return enumConstant;
                }
            }
        }
        return null;
    }

}
