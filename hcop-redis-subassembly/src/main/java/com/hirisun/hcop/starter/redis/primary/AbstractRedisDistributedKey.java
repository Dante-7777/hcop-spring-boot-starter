package com.hirisun.hcop.starter.redis.primary;

import com.hirisun.hcop.starter.redis.key.RedisKey;
import com.hirisun.hcop.starter.redis.service.RedisCacheService;
import org.springframework.data.redis.support.atomic.RedisAtomicLong;

import java.util.Date;
import java.util.Objects;

/**
 * @author: baiMl
 * @title: AbstractRedisDistributedKey
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/5/27 9:35
 */
public abstract class AbstractRedisDistributedKey implements RedisDistributedKey {

    private final RedisCacheService redisCacheService;


    public AbstractRedisDistributedKey(RedisCacheService redisCacheService) {
        this.redisCacheService = redisCacheService;
    }

    /**
     * 得到分布式主键的RedisKey
     *
     * @return 返回主键KEY
     */
    protected abstract String distributedKey();

    /**
     * 获取分布式主键失效日期
     *
     * @return 返回失效日期
     */
    protected abstract Date expireAt();

    /**
     * 当达到了最大的ID过后初始化
     *
     * @return 返回最大的ID
     */
    protected abstract long maxId();

    /**
     * 获取完整的分布式主键
     *
     * @param id 分布式 ID
     * @return
     */
    protected abstract long completeKey(long id);

    @Override
    public long getId() {
        return completeKey(cal());
    }

    private long cal() {
        String key = RedisKey.wrapperRedisKey(distributedKey());
        RedisAtomicLong counter = new RedisAtomicLong(key,
                Objects.requireNonNull(redisCacheService.getRedisTemplate().getConnectionFactory()));
        long increment = counter.getAndIncrement();
        if (increment > maxId()) {
            redisCacheService.del(key);
            return getId();
        }
        counter.expireAt(expireAt());
        return increment;
    }


    @Override
    public Object getObjectId() {
        return completeObjectKey(cal());
    }

    /**
     * 当有不是long的主键的时候，由子类来重写这个方法达到自己的目的
     *
     * @param id 分布式ID
     * @return 返回分布式ID
     */
    protected Object completeObjectKey(long id) {
        return id;
    }
}
