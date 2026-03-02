package com.hirisun.hcop.okhttp.interceptor;

import okhttp3.Interceptor;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * @author: baiMl
 * @title: OkHttpRequestInterceptor
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/6/9 16:33
 */
public class OkHttpRequestInterceptor implements Interceptor {
    private final Logger logger = LoggerFactory.getLogger(OkHttpRequestInterceptor.class);

    @Override
    public Response intercept(Chain chain) throws IOException {
        long start = System.currentTimeMillis();
        Response proceed = chain.proceed(chain.request());
        long end = System.currentTimeMillis();
        if (logger.isInfoEnabled()) {
            logger.info("地址:{} 调用耗时:{}ms", chain.request().url().toString(), (end - start));
        }
        return proceed;
    }
}
