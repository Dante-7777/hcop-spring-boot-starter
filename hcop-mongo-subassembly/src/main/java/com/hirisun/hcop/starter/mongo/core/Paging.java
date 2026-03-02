package com.hirisun.hcop.starter.mongo.core;

/**
 * @author: baiMl
 * @title: Paging
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description: 分页，0代表第一页
 * @date: 2022/9/21 9:27 (星期三)
 */
public class Paging {
    private int pageNo;
    private int pageSize;

    public Paging(int pageNo, int pageSize) {
        this.pageNo = pageNo;
        this.pageSize = pageSize;
    }

    public static Paging of(int pageNo, int pageSize) {

        return new Paging(pageNo, pageSize);
    }

    public void setPageNo(int pageNo) {
        this.pageNo = pageNo;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public int getPageNo() {
        return pageNo;
    }

    public int getPageSize() {
        return pageSize;
    }
}
