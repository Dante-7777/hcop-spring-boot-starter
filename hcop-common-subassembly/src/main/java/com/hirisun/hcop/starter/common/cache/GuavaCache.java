package com.hirisun.hcop.starter.common.cache;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import org.springframework.beans.factory.SmartInitializingSingleton;

import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

/**
 * @author: baiMl
 * @title: GuavaCache
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description: guava本地缓存，支持多种策略
 * @date: 2022/5/19 15:46
 */
public abstract class GuavaCache<K, V> implements ICache<K, V>, SmartInitializingSingleton {

    protected Cache<K, V> cache = null;

    /**
     * 设置缓存的容量
     *
     * @return 返回容量大小
     */
    protected abstract int cacheSize();

    /**
     * 设置缓存失效时长，单位为分钟
     *
     * @return 返回缓存失效的时间
     */
    protected abstract int cacheExpireTimeByMinutes();

    /**
     * 设置缓存的并发级别
     *
     * @return 返回缓存的并发级别，也就是缓存并发的线程数
     */
    protected abstract int concurrencyLevel();


    @Override
    public V getCache(K k, Callable<? extends V> loader) throws ExecutionException {
        return cache.get(k, loader);
    }

    @Override
    public void afterSingletonsInstantiated() {
        cache = CacheBuilder.newBuilder()
                // 设置缓存的最大容量
                .maximumSize(cacheSize())
                // 设置缓存在写入多少分钟后失效
                .expireAfterWrite(cacheExpireTimeByMinutes(), TimeUnit.MINUTES)
                // 设置并发级别为cpu的核数，于cpu进行绑定
                .concurrencyLevel(concurrencyLevel())
                .recordStats() // 开启缓存统计
                .build();
    }

    @Override
    public void putCache(K k, V v) {
        cache.put(k, v);
    }


    @Override
    public V getCacheIfPresent(K k) {
        return cache.getIfPresent(k);
    }

    @Override
    public void removeCache() {
        cache.cleanUp();
    }

    @Override
    public void removeCacheByKey(K k) {
        cache.invalidate(k);
    }

    @Override
    public ConcurrentMap<K, V> asMap() {
        return cache.asMap();
    }
}
