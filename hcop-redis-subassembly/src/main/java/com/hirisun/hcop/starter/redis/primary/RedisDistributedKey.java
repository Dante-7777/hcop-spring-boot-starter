package com.hirisun.hcop.starter.redis.primary;

/**
 * @author: baiMl
 * @title: RedisDistributedKey
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/5/27 9:39
 */
public interface RedisDistributedKey {
    /**
     * 获取分布式ID
     *
     * @return 返回分布式ID
     */
    long getId();

    /**
     * 获取分布式ID，返回对象类型
     *
     * @return
     */
    Object getObjectId();

}
