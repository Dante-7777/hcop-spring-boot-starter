package com.hirisun.hcop.starter.logger.api.impl;

import com.hirisun.hcop.starter.logger.api.ApmLogger;
import com.hirisun.hcop.starter.logger.config.LoggerConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import javax.servlet.http.HttpServletRequest;
import java.lang.management.ManagementFactory;
import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * @author: baiMl
 * @title: ApiLogImpl
 * @projectName: 海联APM应用性能监控系统V1.0-RELEASE
 * @depart 软件事业部
 * @description:
 * @date: 2022/6/17 17:43
 */
public class ApmLogImpl implements ApmLogger {
    private Logger log = LoggerFactory.getLogger(this.getClass());
    private final LoggerConfig config;

    public ApmLogImpl(LoggerConfig config) {
        this.config = config;
    }

    @Override
    public void trace(String format, Object... args) {
        this.setCommonLogInfo(null);
        if(log.isTraceEnabled()){
            log.trace(format, args);
        }
    }

    @Override
    public void trace(String format, HttpServletRequest request, Object... args) {
        this.setCommonLogInfo(request);
        if(log.isTraceEnabled()){
            log.trace(format, args);
        }
    }

    @Override
    public void debug(String format, Object... args) {
        this.setCommonLogInfo(null);
        if(log.isDebugEnabled()){
            log.debug(format, args);
        }
    }

    @Override
    public void debug(String format, HttpServletRequest request, Object... args) {
        this.setCommonLogInfo(request);
        if(log.isDebugEnabled()){
            log.debug(format, args);
        }
    }

    @Override
    public void info(String format, Object... args) {
        this.setCommonLogInfo(null);
        if(log.isInfoEnabled()){
            log.info(format, args);
        }
    }

    @Override
    public void info(String format, HttpServletRequest request, Object... args) {
        this.setCommonLogInfo(request);
        if(log.isInfoEnabled()){
            log.info(format, args);
        }
    }

    @Override
    public void warn(String format, Object... args) {
        this.setCommonLogInfo(null);
        if(log.isWarnEnabled()){
            log.warn(format, args);
        }
    }

    @Override
    public void warn(String format, HttpServletRequest request, Object... args) {
        this.setCommonLogInfo(request);
        if(log.isWarnEnabled()){
            log.warn(format, args);
        }
    }

    @Override
    public void error(String format, Object... args) {
        this.setCommonLogInfo(null);
        if(log.isErrorEnabled()){
            log.error(format, args);
        }
    }

    @Override
    public void error(String format, HttpServletRequest request, Object... args) {
        this.setCommonLogInfo(request);
        if(log.isErrorEnabled()){
            log.error(format, args);
        }
    }

    @Override
    public boolean isErrorEnabled() {
        return log.isErrorEnabled();
    }

    @Override
    public boolean isDebugEnabled() {
        return log.isDebugEnabled();
    }

    @Override
    public boolean isTraceEnabled() {
        return log.isTraceEnabled();
    }

    @Override
    public boolean isWarnEnabled() {
        return log.isWarnEnabled();
    }

    @Override
    public boolean isInfoEnabled() {
        return log.isInfoEnabled();
    }

    /**
     * 设置日志信息
     *
     * @param request
     */
    private void setCommonLogInfo(HttpServletRequest request) {
        if (request != null) {
            MDC.put("ip", this.getIpAddr(request));
        }
        MDC.put("serverIp", config.getServerAddress());
        MDC.put("serverPort", String.valueOf(config.getPort()));
        MDC.put("pid", ManagementFactory.getRuntimeMXBean().getName().split("@")[0]);
        MDC.put("moduleName", config.getModuleName());
        MDC.put("logger", Thread.currentThread().getStackTrace()[3].toString());
    }

    /**
     * 获取当前请求的网络地址
     *
     * @param request
     * @return
     */
    public String getIpAddr(HttpServletRequest request) {
        String ipAddress = request.getHeader("x-forwarded-for");
        if (ipAddress == null || ipAddress.length() == 0 || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("Proxy-Client-IP");
        }
        if (ipAddress == null || ipAddress.length() == 0 || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ipAddress == null || ipAddress.length() == 0 || "unknown".equalsIgnoreCase(ipAddress)) {
            ipAddress = request.getRemoteAddr();
            if (ipAddress.equals("127.0.0.1") || ipAddress.equals("0:0:0:0:0:0:0:1")) {
                //根据网卡取本机配置的IP
                InetAddress inet = null;
                try {
                    inet = InetAddress.getLocalHost();
                } catch (UnknownHostException e) {
                    e.printStackTrace();
                }
                ipAddress = inet.getHostAddress();
            }
        }
        /**
         * 对于通过多个代理的情况，第一个IP为客户端真实IP,多个IP按照','分割
         */
        if (ipAddress != null && ipAddress.length() > 15) {
            if (ipAddress.indexOf(",") > 0) {
                ipAddress = ipAddress.substring(0, ipAddress.indexOf(","));
            }
        }
        return ipAddress;
    }
}
