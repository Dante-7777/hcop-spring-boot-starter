package com.hirisun.hcop.starter.common.plugin;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

/**
 * @author: baiMl
 * @title: SentryConfig
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2023/12/28 9:15 (星期四)
 * @since V2.0
 */
@Data
public class SentryConfig implements PluginSign {

    private String target;
    private Integer port;
    private String token;
    private String name;

    private String postgresAddress;
    private String postgresUsername;
    private Integer initialTransactionEventListSize;
    private Integer initialIssueEventListSize;
    private String alertManagerUrl;
    private ClickhouseConfig clickhouse;

    @Getter
    @Setter
    public static class ClickhouseConfig {
        private String address;
        private String userName;
        private String password;
        private int socketTimeout = 600000;
        private int maxTotal;
        private int maxIdle = 4;
        private int minIdle = 1;
        private int maxWaitMillis = -1;
        private boolean blockWhenExhausted = true;
        private boolean testOnBorrow = false;
        private boolean testOnReturn = false;
        private boolean testWhileIdle = true;

    }
}
