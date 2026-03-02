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

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hirisun.hcop.api.page.PageInfo;

import java.util.List;

/**
 * @author: baiMl
 * @title: PageQuery
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/5/19 15:50
 */
public abstract class PageQuery<T> {
    /**
     * 获取业务分页数据
     *
     * @param page 分页对象
     * @return 返回分页数据
     */
    public abstract IPage<T> getPageData(Page<T> page);

    public PageInfo<T> executePage(int pageNo, int pageSize) {
        PageInfo<T> pageInfo = new PageInfo<>(pageNo, pageSize);
        Page<T> page = new Page<>(pageNo, pageSize);
        IPage<T> pageData = getPageData(page);
        List<T> projectList = pageData.getRecords();
        pageInfo.setTotal((int) pageData.getTotal());
        pageInfo.setTotalList(projectList);
        return pageInfo;
    }
}
