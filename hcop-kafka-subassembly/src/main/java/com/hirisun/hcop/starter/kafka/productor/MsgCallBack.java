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
package com.hirisun.hcop.starter.kafka.productor;

import org.springframework.kafka.support.SendResult;
import org.springframework.lang.Nullable;

/**
 * @author: baiMl
 * @title: MsgCallBack
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/4/24 15:22
 */
public interface MsgCallBack<V> {
    /**
     * 回调处理
     * @param result 发送结果
     */
    void doSuccess(@Nullable SendResult<String,V> result);

    /**
     * 回调出现异常调用
     * @param ex 异常信息
     */
    void doError(Throwable ex);
}
