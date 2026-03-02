package com.hirisun.hcop.starter.kafka.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author: baiMl
 * @title: KafkaTopicConfig
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/5/18 15:33
 *
 */
@Configuration(proxyBeanMethods = false,value = "kafkaTopicConfig")
@ConfigurationProperties(prefix = "kafka")
public class KafkaTopicConfig {
    private final Map<String, List<String>> topics = new HashMap<>();

    public List<String> getTopic(String key) {
        return topics.get(key);
    }

    public Map<String, List<String>> getTopics() {
        return topics;
    }
}
