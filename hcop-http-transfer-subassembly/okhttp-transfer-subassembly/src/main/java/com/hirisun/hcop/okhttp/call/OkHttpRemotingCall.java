package com.hirisun.hcop.okhttp.call;

import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JavaType;
import com.hirisun.hcop.http.transfer.api.HttpPair;
import com.hirisun.hcop.http.transfer.call.AbstractHttpCall;
import com.hirisun.hcop.http.transfer.call.CallProxyMethod;
import com.hirisun.hcop.http.transfer.config.DefaultConfigProperties;
import com.hirisun.hcop.okhttp.configuration.OkHttpConfigProperties;
import com.hirisun.hcop.okhttp.interceptor.OkHttpRequestInterceptor;
import okhttp3.*;
import org.springframework.util.StringUtils;

import javax.net.ssl.*;
import java.io.IOException;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.X509Certificate;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * @author: baiMl
 * @title: OkHttpRemotingCall
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/6/9 16:47
 */
public class OkHttpRemotingCall extends AbstractHttpCall {

    public final MediaType JSON_TYPE = MediaType.parse("application/json; charset=utf-8");

    private final OkHttpClient okHttpClient;

    private final X509TrustManager trustAllCerts = new X509TrustManager() {
        @Override
        public X509Certificate[] getAcceptedIssuers() {
            return new X509Certificate[0];
        }

        @Override
        public void checkClientTrusted(
                X509Certificate[] certs, String authType) {
        }

        @Override
        public void checkServerTrusted(
                X509Certificate[] certs, String authType) {
        }
    };

    public OkHttpRemotingCall(OkHttpConfigProperties httpConfigProperties, DefaultConfigProperties defaultConfigProperties) {
        super(defaultConfigProperties);
        OkHttpClient.Builder builder = new OkHttpClient.Builder();
        HostnameVerifier doNotVerify = (hostname, session) -> true;
        builder.connectTimeout(httpConfigProperties.getConnectTimeout(), TimeUnit.SECONDS)
                .readTimeout(httpConfigProperties.getReadTimeout(), TimeUnit.SECONDS)
                .writeTimeout(httpConfigProperties.getWriteTimeout(), TimeUnit.SECONDS)
                .connectionPool(new ConnectionPool(httpConfigProperties.getMaxIdeConnect(), httpConfigProperties.getKeepLive(),
                        TimeUnit.MINUTES))
                .addInterceptor(new OkHttpRequestInterceptor())
                .retryOnConnectionFailure(httpConfigProperties.isRetryOnConnectionFailure())
                .sslSocketFactory(Objects.requireNonNull(getTrustedSSLSocketFactory()), trustAllCerts)
                .hostnameVerifier(doNotVerify);
        okHttpClient = builder.build();
    }

    private SSLSocketFactory getTrustedSSLSocketFactory() {
        try {
            SSLContext sc = SSLContext.getInstance("SSL");
            sc.init(null, new TrustManager[]{trustAllCerts}, new java.security.SecureRandom());
            return sc.getSocketFactory();
        } catch (KeyManagementException | NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }


    @Override
    protected Object callProxy(CallProxy callProxy) throws Exception {
        Response call = getCall(callProxy);
        JavaType javaType = callProxy.getJavaType();
        Object result = error(call, callProxy.getJavaType().getRawClass());
        if (result == null) {
            assert call.body() != null;
            return readJavaType(javaType, call.body().byteStream());
        }
        return null;
    }

    @Override
    protected Object callProxyReference(CallProxy callProxy) throws Exception {
        Response call = getCall(callProxy);
        TypeReference<?> reference = callProxy.getReference();
        Object result = error(call, reference.getType().getClass());
        if (result == null) {
            assert call.body() != null;
            return readJavaType(reference, call.body().byteStream());
        }
        return null;
    }

    private Response getCall(CallProxy callProxy) throws Exception {
        Request request = buildRequest(callProxy);
        return newCallInvoke(request);
    }

    private Object error(Response call, Class<?> requireClass) throws IOException {
        if (!call.isSuccessful()) {
            assert call.body() != null;
            return JSONObject.parseObject(call.body().string(), requireClass);
        }
        return null;
    }

    private Response newCallInvoke(Request request) throws Exception {
        return okHttpClient.newCall(request).execute();
    }

    private Request buildRequest(CallProxy callProxy) throws Exception {
        CallProxyMethod method = callProxy.getMethod();
        Set<HttpPair<String, String>> body = callProxy.getBody();
        String requestJson = callProxy.getRequestJson();
        String visitUrl = callProxy.getVisitUrl();
        Headers headers = getHeader(callProxy.getHeaders()).build();
        Request request;
        switch (method) {
            case DELETE:
                request = buildDeleteRequest(visitUrl, headers);
                break;
            case GET:
                request = buildGetRequest(visitUrl, headers);
                break;
            case POST:
                request = buildPostRequest(body, requestJson, visitUrl, headers);
                break;
            case PATCH:
                request = buildPatchRequest(body, requestJson, visitUrl, headers);
                break;
            case PUT:
                request = buildPutRequest(body, requestJson, visitUrl, headers);
                break;
            default:
                request = null;
                break;
        }
        if (request == null) {
            throw new Exception("错误的调用方式");
        }
        return request;
    }


    private Request buildPostRequest(Set<HttpPair<String, String>> postParams, String json, String url, Headers headers) {
        if (postParams != null && !postParams.isEmpty()) {
            FormBody.Builder builder = getBuilder(postParams);
            return new Request.Builder().url(url)
                    .post(builder.build()).headers(headers).build();
        } else if (!StringUtils.isEmpty(json)) {
            return new Request.Builder().url(url)
                    .post(RequestBody.create(JSON_TYPE, json)).headers(headers).build();
        }
        return new Request.Builder().url(url).headers(headers).build();
    }

    private Request buildPutRequest(Set<HttpPair<String, String>> postParams, String json, String url, Headers headers) {
        if (postParams != null && !postParams.isEmpty()) {
            FormBody.Builder builder = getBuilder(postParams);
            return new Request.Builder().url(url)
                    .put(builder.build()).headers(headers).build();
        } else if (!StringUtils.isEmpty(json)) {
            return new Request.Builder().url(url)
                    .put(RequestBody.create(JSON_TYPE, json)).headers(headers).build();
        }
        return new Request.Builder().url(url).headers(headers).build();
    }

    private Request buildPatchRequest(Set<HttpPair<String, String>> postParams, String json, String url, Headers headers) {
        if (postParams != null && !postParams.isEmpty()) {
            FormBody.Builder builder = getBuilder(postParams);
            return new Request.Builder().url(url)
                    .patch(builder.build()).headers(headers).build();
        } else if (!StringUtils.isEmpty(json)) {
            return new Request.Builder().url(url)
                    .patch(RequestBody.create(JSON_TYPE, json)).headers(headers).build();
        }
        return new Request.Builder().url(url).headers(headers).build();
    }

    private Request buildGetRequest(String url, Headers headers) {
        return new Request.Builder().url(url).get().headers(headers).build();
    }


    private Request buildDeleteRequest(String url, Headers headers) {
        return new Request.Builder().url(url).delete().headers(headers).build();
    }


    private FormBody.Builder getBuilder(Set<HttpPair<String, String>> postParams) {
        FormBody.Builder builder = new FormBody.Builder();
        Optional.ofNullable(postParams).ifPresent(h ->{
            for (HttpPair<String, String> postParam : h) {
                builder.add(postParam.getKey(), postParam.getValue());
            }
        });
        return builder;
    }


    private Headers.Builder getHeader(Set<HttpPair<String, String>> headers) {
        Headers.Builder headerBuilder = new Headers.Builder();
        Optional.ofNullable(headers).ifPresent(h ->{
            for (HttpPair<String, String> header : h) {
                headerBuilder.add(header.getKey(), header.getValue());
            }
        });
        return headerBuilder;
    }
}
