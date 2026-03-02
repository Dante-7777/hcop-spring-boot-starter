package com.hirisun.hcop.starter.logger.api;

import javax.servlet.http.HttpServletRequest;

/**
 * @author: baiMl
 * @title: ApmLogger
 * @projectName: 海联APM应用性能监控系统V1.0-RELEASE
 * @depart 软件事业部
 * @description:
 * @date: 2022/6/17 17:42
 */
public interface ApmLogger {

    void trace(String format, Object... args);

    void trace(String format, HttpServletRequest request, Object... args);

    void debug(String format, Object... args);

    void debug(String format, HttpServletRequest request, Object... args);

    void info(String format, Object... args);

    void info(String format, HttpServletRequest request, Object... args);

    void warn(String format, Object... args);

    void warn(String format, HttpServletRequest request, Object... args);

    void error(String format, Object... args);

    void error(String format, HttpServletRequest request, Object... args);

    boolean isErrorEnabled();

    boolean isDebugEnabled();

    boolean isTraceEnabled();

    boolean isWarnEnabled();

    boolean isInfoEnabled();
}
