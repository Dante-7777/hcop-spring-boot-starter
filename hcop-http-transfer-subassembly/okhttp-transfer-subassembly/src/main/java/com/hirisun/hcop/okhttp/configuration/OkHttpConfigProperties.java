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
package com.hirisun.hcop.okhttp.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * @author: baiMl
 * @title: OkHttpConfigProperties
 * @projectName: 统一中心
 * @depart 软件事业部
 * @description:
 * @date: 2022/2/22 17:15
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties
@ConfigurationProperties(prefix = "spring.http.transfer.okhttp")
@Data
public class OkHttpConfigProperties {
    /**
     * 是否启用okhttp
     */
    private boolean enable;
    /**
     * 连接超时时间 单位：秒
     */
    private int connectTimeout = 30;
    /**
     * 读取数据超时时间 单位：秒
     */
    private int readTimeout = 30;
    /**
     * 写数据超时时间 单位：秒
     */
    private int writeTimeout = 30;
    /**
     * 连接失败是是否重新连接
     */
    private boolean retryOnConnectionFailure = true;
    /**
     * 最大的连接数
     */
    private int maxIdeConnect = 200;
    /**
     * 保持连接时间 单位：分钟
     */
    private int keepLive = 5;
}
