package com.hirisun.hcop.starter.redis.key;

import com.hirisun.hcop.starter.common.configuration.SpringApplicationContext;
import org.springframework.core.env.Environment;

/**
 * @author: baiMl
 * @title: RedisKey
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/5/19 15:35
 */
public final class RedisKey {

    public final static String REDIS_KEY = "apm:%s:%s";

    public final static String DISTRIBUTED_KEY = "distributed";


    public static String wrapperRedisKey(String currentKey) {
        Environment environment = SpringApplicationContext.getEnvironment();
        String prefix = "dev";
        if (environment != null) {
            String[] activeProfiles = environment.getActiveProfiles();
            prefix = activeProfiles[0];
        }
        return String.format(REDIS_KEY, prefix, currentKey);

    }
}
