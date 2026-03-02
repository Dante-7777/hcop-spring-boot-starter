package com.hirisun.hcop.swagger;

/**
 * @author: baiMl
 * @title: SwaggerExcludePath
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description: 拦截器需要排除的swagger路径
 * @date: 2022/5/19 14:55
 */
public final class SwaggerExcludePath {

    public static final String[] SWAGGER_EXCLUDE_PATH = new String[]{"/swagger-resources/**", "/webjars/**", "/v2/**",
            "/doc.html", "/swagger-ui.html", "*.html", "/ui/**" };
}
