package com.hirisun.hcop.httpclient.call;

import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JavaType;
import com.hirisun.hcop.api.exception.CommonErrorEnum;
import com.hirisun.hcop.api.result.ApiResult;
import com.hirisun.hcop.http.transfer.api.HttpPair;
import com.hirisun.hcop.http.transfer.call.AbstractHttpCall;
import com.hirisun.hcop.http.transfer.call.CallProxyMethod;
import com.hirisun.hcop.http.transfer.config.DefaultConfigProperties;
import com.hirisun.hcop.httpclient.configuration.HttpClientConfigProperties;
import org.apache.http.Header;
import org.apache.http.HttpResponse;
import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.*;
import org.apache.http.concurrent.FutureCallback;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.DefaultRedirectStrategy;
import org.apache.http.impl.nio.client.CloseableHttpAsyncClient;
import org.apache.http.impl.nio.client.HttpAsyncClients;
import org.apache.http.impl.nio.reactor.IOReactorConfig;
import org.apache.http.message.BasicHeader;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * @author: baiMl
 * @title: HttpclientRemotingCall
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/6/10 11:30
 */
public class HttpclientRemotingCall extends AbstractHttpCall {
    private final Logger logger = LoggerFactory.getLogger(HttpclientRemotingCall.class);

    protected static final String HTTP_HEADER_CONTENT_TYPE = "Content-Type";

    private static final String HTTP_CONTENT_VALUE = "application/json; charset=utf-8";


    private static final Charset DEFAULT_CHARSET = StandardCharsets.UTF_8;

    public static final String MSG_UNKNOWN_COMMAND_PREFIX = "Unknown command";

    private final CloseableHttpAsyncClient httpClient;

    public HttpclientRemotingCall(DefaultConfigProperties defaultConfigProperties, HttpClientConfigProperties httpClientConfigProperties) {
        super(defaultConfigProperties);
        HttpClientConfigProperties configuration = initConfig(httpClientConfigProperties);
        /**
         * 初始化HTTPCLIENT
         */
        IOReactorConfig ioConfig = IOReactorConfig.custom().setConnectTimeout(configuration.getConnectTimeout())
                .setSoTimeout(configuration.getSocketTimeout())
                .setIoThreadCount(configuration.getPoolSize()).build();
        httpClient = HttpAsyncClients.custom().setRedirectStrategy(new DefaultRedirectStrategy() {
            @Override
            protected boolean isRedirectable(final String method) {
                return false;
            }
        }).setMaxConnTotal(configuration.getMaxConnect()).
                setMaxConnPerRoute(configuration.getMaxPerRoute()).
                setDefaultIOReactorConfig(ioConfig).build();
        httpClient.start();
    }

    private HttpClientConfigProperties initConfig(HttpClientConfigProperties httpClientConfigProperties) {
        if (httpClientConfigProperties == null) {
            httpClientConfigProperties = new HttpClientConfigProperties();
            httpClientConfigProperties.setConnectTimeout(3000);
            httpClientConfigProperties.setSocketTimeout(10000);
            httpClientConfigProperties.setPoolSize(Runtime.getRuntime().availableProcessors());
            httpClientConfigProperties.setMaxConnect(4000);
            httpClientConfigProperties.setMaxPerRoute(1000);
        }
        return httpClientConfigProperties;
    }

    private HttpUriRequest buildRequest(CallProxy callProxy) throws Exception {
        CallProxyMethod method = callProxy.getMethod();
        Set<HttpPair<String, String>> body = callProxy.getBody();
        String requestJson = callProxy.getRequestJson();
        String visitUrl = callProxy.getVisitUrl();
        List<Header> headers = getHeaders(callProxy.getHeaders());
        HttpUriRequest request;
        switch (method) {
            case DELETE:
                request = buildDelete(visitUrl, headers);
                break;
            case GET:
                request = buildGet(visitUrl, headers);
                break;
            case POST:
                request = buildPost(visitUrl, body, requestJson, headers);
                break;
            case PATCH:
                request = buildPatch(visitUrl, body, requestJson, headers);
                break;
            case PUT:
                request = buildPut(visitUrl, body, requestJson, headers);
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

    @Override
    protected Object callProxy(CallProxy callProxy) throws Exception {
        return getResult(getCall(callProxy), callProxy.getJavaType().getRawClass());
    }

    private CompletableFuture<Object> getCall(CallProxy callProxy) throws Exception {
        HttpUriRequest request = buildRequest(callProxy);
        return executeCommand(request, callProxy.getJavaType(), callProxy.getReference());
    }

    @Override
    protected Object callProxyReference(CallProxy callProxy) throws Exception {
        return getResult(getCall(callProxy), callProxy.getReference().getType().getClass());
    }

    /**
     * 执行http client远程调用
     *
     * @param request httpclient远程调用对象
     * @return 返回调用结果
     */
    private CompletableFuture<Object> executeCommand(HttpUriRequest request, JavaType javaType, TypeReference<?> reference) {
        CompletableFuture<Object> completableFuture = new CompletableFuture<>();
        httpClient.execute(request, new FutureCallback<HttpResponse>() {
            @Override
            public void completed(HttpResponse httpResponse) {
                int statusCode = httpResponse.getStatusLine().getStatusCode();
                try {
                    Object value = getBody(httpResponse, javaType, reference, statusCode);
                    if (isSuccess(statusCode)) {
                        completableFuture.complete(value);
                    } else {
                        if (isCommandNotFound(statusCode, value.toString())) {
                            completableFuture.completeExceptionally(new CallInvokeException(ApiResult.ofFail(statusCode, "目标路径未找到" + request.getURI().getPath()).buildResultJson()));
                        } else {
                            completableFuture.completeExceptionally(new CallInvokeException(value.toString()));
                        }
                    }
                } catch (Exception exception) {
                    completableFuture.completeExceptionally(exception);
                    exception.printStackTrace();
                    logger.error("HTTP request failed: {}", request.getURI().toString(), exception);
                }
            }

            @Override
            public void failed(Exception e) {
                completableFuture.completeExceptionally(e);
                logger.error("HTTP request failed: {}", request.getURI().toString(), e);
            }

            @Override
            public void cancelled() {
                completableFuture.complete(null);
            }
        });
        return completableFuture;

    }

    private Object getBody(HttpResponse response, JavaType javaType, TypeReference<?> reference, int statusCode) throws Exception {
        Charset charset = null;
        try {
            String contentTypeStr = response.getFirstHeader(HTTP_HEADER_CONTENT_TYPE).getValue();
            if (!StringUtils.isEmpty(contentTypeStr)) {
                ContentType contentType = ContentType.parse(contentTypeStr);
                charset = contentType.getCharset();
            }
        } catch (Exception ignore) {
            ignore.printStackTrace();
            logger.error(ignore.getMessage());
        }
        if (charset == null) {
            charset = Charset.defaultCharset();
        }
        if (statusCode == 200) {
            if (javaType != null) {
                return readJavaType(javaType, response.getEntity().getContent());
            }
            if (reference != null) {
                return readJavaType(reference, response.getEntity().getContent());
            }
        }
        return EntityUtils.toString(response.getEntity(), charset);

    }

    private boolean isSuccess(int statusCode) {
        return statusCode >= 200 && statusCode < 300;
    }

    private boolean isCommandNotFound(int statusCode, String body) {
        return statusCode == 400 && !StringUtils.isEmpty(body) && body.contains(MSG_UNKNOWN_COMMAND_PREFIX);
    }

    private HttpPost buildPost(String url, Set<HttpPair<String, String>> body, String json, List<Header> headers) {
        HttpPost http = new HttpPost(url);
        configHttp(body, json, headers, http);
        return http;
    }

    private HttpPatch buildPatch(String url, Set<HttpPair<String, String>> body, String json, List<Header> headers) {
        HttpPatch http = new HttpPatch(url);
        configHttp(body, json, headers, http);
        return http;
    }

    private HttpPut buildPut(String url, Set<HttpPair<String, String>> body, String json, List<Header> headers) {
        HttpPut http = new HttpPut(url);
        configHttp(body, json, headers, http);
        return http;
    }

    private HttpGet buildGet(String url, List<Header> headers) {
        HttpGet http = new HttpGet(url);
        configHeader(headers, http);
        return http;
    }

    private HttpDelete buildDelete(String url, List<Header> headers) {
        HttpDelete http = new HttpDelete(url);
        configHeader(headers, http);
        return http;
    }

    private void configHeader(List<Header> headers, HttpRequestBase http) {
        if (Optional.ofNullable(headers).isPresent()) {
            headers.forEach(http::setHeader);
        }
    }

    private void configHttp(Set<HttpPair<String, String>> body, String json, List<Header> headers, HttpEntityEnclosingRequestBase http) {
        if (Optional.ofNullable(body).isPresent() && !body.isEmpty()) {
            List<NameValuePair> pairs = new ArrayList<>();
            for (HttpPair<String, String> httpPair : body) {
                pairs.add(new BasicNameValuePair(httpPair.getKey(), httpPair.getValue()));
            }
            if (!pairs.isEmpty()) {
                http.setEntity(new UrlEncodedFormEntity(pairs, DEFAULT_CHARSET));
            }
        } else {
            //创建指定内容和编码的字符串实体类
            StringEntity entity = new StringEntity(json, DEFAULT_CHARSET);
            //设置请求参数
            http.setEntity(entity);
            http.setHeader(HTTP_HEADER_CONTENT_TYPE, HTTP_CONTENT_VALUE);
        }
        if (Optional.ofNullable(headers).isPresent()) {
            headers.forEach(http::setHeader);
        }
    }

    private List<Header> getHeaders(Set<HttpPair<String, String>> httpHeaders) {
        List<Header> headers = new ArrayList<>();
        Optional.ofNullable(httpHeaders).ifPresent(h -> {
            for (HttpPair<String, String> header : h) {
                headers.add(new BasicHeader(header.getKey(), header.getValue()));
            }
        });
        return headers;
    }

    private Object getResult(CompletableFuture<Object> future, Class<?> requireClass) throws Exception {
        try {
            return future.whenComplete((o, throwable) -> logger.info("处理完毕")).get();
        } catch (Exception e) {
            e.printStackTrace();
            logger.info(e.getMessage());
            return future.exceptionally(throwable -> {
                CallInvokeException exception = null;
                if (throwable instanceof CallInvokeException) {
                    exception = (CallInvokeException) throwable;
                } else if (throwable.getCause() != null && throwable.getCause() instanceof CallInvokeException) {
                    exception = (CallInvokeException) throwable.getCause();
                }
                if (exception != null) {
                    return JSONObject.parseObject(exception.getExceptionMessage(), requireClass);
                } else {
                    return ApiResult.ofFail(CommonErrorEnum.EXCEPTION);
                }
            }).get();
        }
    }

}
