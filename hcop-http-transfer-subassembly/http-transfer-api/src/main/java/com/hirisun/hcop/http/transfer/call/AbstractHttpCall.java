package com.hirisun.hcop.http.transfer.call;

import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.JsonEncoding;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.InvalidDefinitionException;
import com.hirisun.hcop.http.transfer.api.HttpPair;
import com.hirisun.hcop.http.transfer.api.HttpRemotingCall;
import com.hirisun.hcop.http.transfer.config.DefaultConfigProperties;
import lombok.Builder;
import lombok.Data;
import org.springframework.core.GenericTypeResolver;
import org.springframework.lang.Nullable;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Type;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * @author: baiMl
 * @title: HttpCall
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/6/9 16:55
 */
public abstract class AbstractHttpCall implements HttpRemotingCall {
    protected ObjectMapper objectMapper;
    protected final Map<String, JsonEncoding> ENCODINGS;
    protected final DefaultConfigProperties defaultConfigProperties;

    public AbstractHttpCall(DefaultConfigProperties defaultConfigProperties) {
        this.defaultConfigProperties = defaultConfigProperties;
        this.objectMapper = new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        ENCODINGS = new HashMap<>(JsonEncoding.values().length);
        for (JsonEncoding encoding : JsonEncoding.values()) {
            ENCODINGS.put(encoding.getJavaName(), encoding);
        }

        ENCODINGS.put("US-ASCII", JsonEncoding.UTF8);
    }


    protected JavaType getJavaType(Type type, @Nullable Class<?> contextClass) {
        return this.objectMapper.constructType(GenericTypeResolver.resolveType(type, contextClass));
    }

    protected Object readJavaType(JavaType javaType, InputStream inputStream) throws IOException {
        return readJavaType(javaType, null, inputStream, Charset.defaultCharset());
    }

    private <T> Object readJavaType(JavaType javaType, TypeReference<T> reference, InputStream inputStream, Charset charset) throws IOException {
        Assert.state(objectMapper != null, "No ObjectMapper for " + javaType);
        try {
            if (isUnicode(charset)) {
                if (javaType != null) {
                    return objectMapper.readValue(inputStream, javaType);
                }
                if (reference != null) {
                    return objectMapper.readValue(inputStream, reference);
                }
            } else {
                Reader reader = new InputStreamReader(inputStream, charset);
                if (javaType != null) {
                    return objectMapper.readValue(reader, javaType);
                }
                if (reference != null) {
                    return objectMapper.readValue(reader, reference);
                }
            }
        } catch (InvalidDefinitionException ex) {
            throw new RuntimeException("Type definition error: " + ex.getType(), ex);
        } catch (JsonProcessingException ex) {
            throw new RuntimeException("JSON parse error: " + ex.getOriginalMessage(), ex);
        }
        return null;
    }


    protected <T> Object readJavaType(TypeReference<T> reference, InputStream inputStream) throws IOException {
        return readJavaType(null, reference, inputStream, Charset.defaultCharset());
    }

    /**
     * 调用返回指定class对象的结果
     *
     * @param callProxy 调用保证代理对象
     * @return 返回调用结果
     * @throws Exception 抛出异常
     */
    protected abstract Object callProxy(CallProxy callProxy) throws Exception;

    /**
     * 调用返回指定应用类型对象的结果
     *
     * @param callProxy 调用保证代理对象
     * @return 返回调用结果
     * @throws Exception 抛出异常
     */
    protected abstract Object callProxyReference(CallProxy callProxy) throws Exception;

    @Override
    public <T> T deleteCall(Set<HttpPair<String, String>> headers, Map<String, String> query, String uri, Class<T> target) throws Exception {
        CallProxy callProxy = buildGetTypeCallProxy(uri, query, headers, getJavaType(target, null), null, CallProxyMethod.DELETE);
        return (T) callProxy(callProxy);
    }

    @Override
    public <T> T deleteCall(Set<HttpPair<String, String>> headers, Map<String, String> query, String uri, TypeReference<T> reference) throws Exception {
        CallProxy callProxy = buildGetTypeCallProxy(uri, query, headers, null, reference, CallProxyMethod.DELETE);
        return (T) callProxyReference(callProxy);
    }

    @Override
    public <T> T getCall(Set<HttpPair<String, String>> headers, Map<String, String> query, String uri, Class<T> target) throws Exception {
        CallProxy callProxy = buildGetTypeCallProxy(uri, query, headers, getJavaType(target, null), null, CallProxyMethod.GET);
        return (T) callProxy(callProxy);
    }

    @Override
    public <T> T getCall(Set<HttpPair<String, String>> headers, Map<String, String> query, String uri, TypeReference<T> reference) throws Exception {
        CallProxy callProxy = buildGetTypeCallProxy(uri, query, headers, null, reference, CallProxyMethod.GET);
        return (T) callProxyReference(callProxy);
    }

    @Override
    public <T> T putCall(Set<HttpPair<String, String>> headers, Set<HttpPair<String, String>> body, JSONObject jsonBody, String uri, Class<T> target) throws Exception {
        CallProxy callProxy = buildPostTypeCallProxy(uri, null, headers, body, jsonBody, getJavaType(target, null), null, CallProxyMethod.PUT);
        return (T) callProxy(callProxy);
    }

    @Override
    public <T> T putCall(Set<HttpPair<String, String>> headers, Set<HttpPair<String, String>> body, JSONObject jsonBody, String uri, TypeReference<T> reference) throws Exception {
        CallProxy callProxy = buildPostTypeCallProxy(uri, null, headers, body, jsonBody, null, reference, CallProxyMethod.PUT);
        return (T) callProxyReference(callProxy);
    }

    @Override
    public <T> T patchCall(Set<HttpPair<String, String>> headers, Set<HttpPair<String, String>> body, JSONObject jsonBody, String uri, Class<T> target) throws Exception {
        CallProxy callProxy = buildPostTypeCallProxy(uri, null, headers, body, jsonBody, getJavaType(target, null), null, CallProxyMethod.PATCH);
        return (T) callProxy(callProxy);
    }

    @Override
    public <T> T patchCall(Set<HttpPair<String, String>> headers, Set<HttpPair<String, String>> body, JSONObject jsonBody, String uri, TypeReference<T> reference) throws Exception {
        CallProxy callProxy = buildPostTypeCallProxy(uri, null, headers, body, jsonBody, null, reference, CallProxyMethod.PATCH);
        return (T) callProxyReference(callProxy);
    }

    @Override
    public <T> T postCall(Set<HttpPair<String, String>> headers, Set<HttpPair<String, String>> body, JSONObject jsonBody, String uri, Class<T> target) throws Exception {
        CallProxy callProxy = buildPostTypeCallProxy(uri, null, headers, body, jsonBody, getJavaType(target, null), null, CallProxyMethod.POST);
        return (T) callProxy(callProxy);
    }

    @Override
    public <T> T postCall(Set<HttpPair<String, String>> headers, Set<HttpPair<String, String>> body, JSONObject jsonBody, String uri, TypeReference<T> reference) throws Exception {
        CallProxy callProxy = buildPostTypeCallProxy(uri, null, headers, body, jsonBody, null, reference, CallProxyMethod.POST);
        return (T) callProxyReference(callProxy);
    }

    private <T> CallProxy buildGetTypeCallProxy(String uri, Map<String, String> query, Set<HttpPair<String, String>> headers
            , JavaType javaType, TypeReference<T> reference, CallProxyMethod method) {
        return CallProxy.builder()
                .visitUrl(buildRequestUrl(uri, query))
                .headers(headers)
                .method(method)
                .javaType(javaType)
                .reference(reference).build();
    }

    private <T> CallProxy buildPostTypeCallProxy(String uri, Map<String, String> query, Set<HttpPair<String, String>> headers,
                                                 Set<HttpPair<String, String>> body, JSONObject jsonBody
            , JavaType javaType, TypeReference<T> reference, CallProxyMethod method) {
        return CallProxy.builder()
                .visitUrl(buildRequestUrl(uri, query))
                .headers(headers)
                .body(body)
                .requestJson(jsonBody == null ? "" : jsonBody.toJSONString())
                .method(method)
                .javaType(javaType)
                .reference(reference).build();
    }

    private boolean isUnicode(Charset charset) {
        return ENCODINGS.containsKey(charset.name()) ||
                "UTF-16".equals(charset.name()) ||
                "UTF-32".equals(charset.name());
    }


    protected String buildRequestUrl(String defineUrl, Map<String, String> query) {
        String configUrl = defaultConfigProperties.getDefaultUrl();
        String protoType = "http://";
        if (StringUtils.isEmpty(configUrl) && (StringUtils.isEmpty(defineUrl) || !defineUrl.startsWith(protoType))) {
            throw new RuntimeException("远程调用出现异常，无可用的地址，如果没有配置默认地址，那么请在方法调用传入完整的地址");
        }
        String visitUrl;
        if (defineUrl.startsWith(protoType)) {
            visitUrl = defineUrl;
        } else {
            visitUrl = String.format("%s%s", configUrl, defineUrl);
        }
        StringBuilder queryString = new StringBuilder();
        Optional.ofNullable(query).ifPresent(q -> {
            queryString.append("?");
            for (Map.Entry<String, String> entry : q.entrySet()) {
                queryString.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
            }
            int querySize = queryString.length();
            queryString.delete(querySize - 1, querySize);
        });
        return String.format("%s%s", visitUrl, queryString);
    }


    @Data
    @Builder
    protected static class CallProxy {
        private Set<HttpPair<String, String>> headers;
        private Set<HttpPair<String, String>> body;
        private CallProxyMethod method;
        private String requestJson;
        private JavaType javaType;
        private TypeReference<?> reference;
        private String visitUrl;
    }


}
