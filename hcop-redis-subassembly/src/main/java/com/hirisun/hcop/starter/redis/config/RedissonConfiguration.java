package com.hirisun.hcop.starter.redis.config;

import org.apache.commons.lang.StringUtils;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.ClusterServersConfig;
import org.redisson.config.Config;
import org.redisson.config.SentinelServersConfig;
import org.redisson.config.SingleServerConfig;
import org.springframework.beans.BeanInstantiationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author: baiMl
 * @title: RedissonConfiguration
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/5/19 15:06
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnClass(Redisson.class)
@ConditionalOnProperty(prefix = "redisson.client", value = "enable", havingValue = "true")
public class RedissonConfiguration {

    private final String schema = "redis://%s";
    @Autowired
    private RedisProperties redisProperties;
    /**
     * 单机模式
     *
     * @return
     */
    @Bean
    @ConditionalOnProperty(prefix = "redisson.client", value = "mode", havingValue = "single")
    public RedissonClient singleRedisson() {
        String addrFormat = "redis://%s:%d";
        Config config = new Config();
        String redisAddr = String.format(addrFormat, redisProperties.getHost(), redisProperties.getPort());
        SingleServerConfig singleServerConfig = config.useSingleServer();
        singleServerConfig.setAddress(redisAddr).setDatabase(redisProperties.getDatabase());
        if (StringUtils.isNotBlank(redisProperties.getPassword())) {
            singleServerConfig.setPassword(redisProperties.getPassword());
        }
        return Redisson.create(config);
    }

    /**
     * 集群模式
     *
     * @return
     */
    @Bean
    @ConditionalOnProperty(prefix = "redisson.client", value = "mode", havingValue = "cluster")
    public RedissonClient clusterRedisson() {
        Config config = new Config();
        RedisProperties.Cluster cluster = redisProperties.getCluster();
        if (cluster == null) {
            throw new BeanInstantiationException(RedissonClient.class, "cluster nodes is null");
        }
        List<String> addressList = cluster.getNodes().stream().map(item -> String.format(schema, item)).collect(Collectors.toList());
        ClusterServersConfig clusterServersConfig = config.useClusterServers();
        clusterServersConfig.addNodeAddress(addressList.toArray(new String[addressList.size()]));
        if (StringUtils.isNotBlank(redisProperties.getPassword())) {
            clusterServersConfig.setPassword(redisProperties.getPassword());
        }
        return Redisson.create(config);
    }

    /**
     * 哨兵模式
     *
     * @return
     */
    @Bean
    @ConditionalOnProperty(prefix = "redisson.client", value = "mode", havingValue = "sentinel")
    public RedissonClient sentinelRedisson() {
        Config config = new Config();
        RedisProperties.Sentinel sentinel = redisProperties.getSentinel();
        if (sentinel == null) {
            throw new BeanInstantiationException(RedissonClient.class, "sentinel nodes is null");
        }
        List<String> addressList = sentinel.getNodes().stream().map(item -> String.format(schema, item)).collect(Collectors.toList());
        SentinelServersConfig sentinelServersConfig = config.useSentinelServers();
        sentinelServersConfig.addSentinelAddress(addressList.toArray(new String[addressList.size()]))
                .setMasterName(sentinel.getMaster());
        if (StringUtils.isNotBlank(redisProperties.getPassword())) {
            sentinelServersConfig.setPassword(redisProperties.getPassword());
        }
        return Redisson.create(config);
    }


}
