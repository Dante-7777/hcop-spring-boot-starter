package com.hirisun.hcop.starter.common.cache;

import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutionException;

/**
 * @author: baiMl
 * @title: ICache
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/5/19 15:45
 */
public interface ICache<K, V> {

    /**
     * 设置缓存
     *
     * @param k 缓存键
     * @param v 缓存值
     */
    void putCache(K k, V v);

    /**
     * 获取缓存
     *
     * @param k 缓存键
     * @return 返回缓存值
     */
    V getCache(K k, Callable<? extends V> loader) throws ExecutionException;

    /**
     * 获取缓存如果存在
     *
     * @param k 缓存键
     * @return 返回缓存值
     */
    V getCacheIfPresent(K k);

    /**
     * 清除缓存
     */
    void removeCache();

    /**
     * 清除指定key的缓存
     *
     * @param k key
     */
    void removeCacheByKey(K k);

    /**
     * 获取所有的缓存
     *
     * @return
     */
    ConcurrentMap<K, V> asMap();
}
