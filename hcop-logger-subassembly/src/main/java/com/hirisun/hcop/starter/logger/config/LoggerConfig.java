package com.hirisun.hcop.starter.logger.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.context.WebServerInitializedEvent;
import org.springframework.context.ApplicationListener;

import javax.servlet.*;
import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.UUID;

/**
 * @author: baiMl
 * @title: LoggerConfig
 * @projectName: 海联APM应用性能监控系统V1.0-RELEASE
 * @depart 软件事业部
 * @description:
 * @date: 2022/6/17 17:41
 */
public class LoggerConfig implements ApplicationListener<WebServerInitializedEvent>, Filter {
    private final Logger log = LoggerFactory.getLogger(this.getClass());
    @Value("${server.port}")
    private Integer port;
    @Value("${spring.application.name}")
    private String moduleName;

    public Integer getPort() {
        return port;
    }
    public String getModuleName() {
        return moduleName;
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        try{
            String traceId = UUID.randomUUID().toString().replace("-", "");
            MDC.put("traceId", traceId);
            filterChain.doFilter(servletRequest, servletResponse);
        }catch (Exception e){
            log.error("添加traceId出错，错误信息：{}",e.getMessage());
        }finally {
            MDC.remove("traceId");
        }
    }

    @Override
    public void onApplicationEvent(WebServerInitializedEvent webServerInitializedEvent) {
        try {
            this.port=webServerInitializedEvent.getWebServer().getPort();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public String getServerAddress(){
        InetAddress address;
        try {
            address = InetAddress.getLocalHost();
            return address.getHostAddress();
        } catch (UnknownHostException e) {
            log.error("添加traceId出错，错误信息：{}",e.getMessage());
        }
        return "";
    }
}
