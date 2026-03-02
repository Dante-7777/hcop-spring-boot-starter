package com.hirisun.hcop.http.transfer.api;

import com.fasterxml.jackson.databind.JavaType;
import lombok.Data;

import java.util.HashSet;
import java.util.Set;

/**
 * @author: baiMl
 * @title: InvokeProxy
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/6/9 16:24
 */
@Data
public class InvokeProxy {
    private Set<HttpPair<String, String>> headers = new HashSet<>();
    private Set<HttpPair<String, String>> forms = new HashSet<>();
    private String requestJson;
    private String queryString;
    private JavaType javaType;
    private String defaultUrl;
}
