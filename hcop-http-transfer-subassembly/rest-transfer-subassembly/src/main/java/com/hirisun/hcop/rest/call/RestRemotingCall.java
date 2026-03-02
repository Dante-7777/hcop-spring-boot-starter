package com.hirisun.hcop.rest.call;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JavaType;
import com.hirisun.hcop.http.transfer.api.HttpPair;
import com.hirisun.hcop.http.transfer.call.AbstractHttpCall;
import com.hirisun.hcop.http.transfer.config.DefaultConfigProperties;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;
import java.util.Set;

/**
 * @author: baiMl
 * @title: RestRemotingCall
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/6/10 12:53
 */
public class RestRemotingCall extends AbstractHttpCall {

    private final RestTemplate restTemplate;

    public RestRemotingCall(DefaultConfigProperties defaultConfigProperties, RestTemplate restTemplate) {
        super(defaultConfigProperties);
        this.restTemplate = restTemplate;
    }

    @Override
    protected Object callProxy(CallProxy callProxy) throws Exception {
        return invoke(callProxy);
    }

    @Override
    protected Object callProxyReference(CallProxy callProxy) throws Exception {
        return invoke(callProxy);
    }

    private Object invoke(CallProxy proxy) {
        HttpMethod httpMethod;
        switch (proxy.getMethod()) {
            case PUT:
                httpMethod = HttpMethod.PUT;
                break;
            case PATCH:
                httpMethod = HttpMethod.PATCH;
                break;
            case POST:
                httpMethod = HttpMethod.POST;
                break;
            case GET:
                httpMethod = HttpMethod.GET;
                break;
            case DELETE:
                httpMethod = HttpMethod.DELETE;
                break;
            default:
                httpMethod = null;
                break;
        }
        if (httpMethod == null) {
            throw new RuntimeException("错误的请求方式");
        }
        HttpEntity<?> httpEntity = buildHttpEntity(proxy.getBody(), proxy.getRequestJson(), proxy.getHeaders());
        JavaType javaType = proxy.getJavaType();
        TypeReference<?> reference = proxy.getReference();
        if (javaType != null) {
            return restInvoke(httpEntity, proxy.getVisitUrl(), httpMethod, javaType.getRawClass());
        }
        if (reference != null) {
            ParameterizedTypeReference<Object> objectParameterizedTypeReference = ParameterizedTypeReference.forType(reference.getType());
            return restTemplate.exchange(proxy.getVisitUrl(), httpMethod, httpEntity, objectParameterizedTypeReference).getBody();
        }
        return null;
    }

    private <T> T restInvoke(HttpEntity<?> entity, String path, HttpMethod httpMethod, Class<T> clazz) {
        ResponseEntity<T> exchange = restTemplate.exchange(path, httpMethod, entity, clazz);
        return exchange.getBody();
    }

    private HttpEntity<?> buildHttpEntity(Set<HttpPair<String, String>> body, String json, Set<HttpPair<String, String>> headers) {
        HttpHeaders header = getHeader(headers);
        if (StringUtils.isEmpty(json)) {
            return new HttpEntity<>(getBody(body), header);
        }
        return new HttpEntity<>(json, header);
    }


    private HttpHeaders getHeader(Set<HttpPair<String, String>> headers) {
        HttpHeaders httpHeaders = new HttpHeaders();
        Optional.ofNullable(headers).ifPresent(h -> {
            for (HttpPair<String, String> header : h) {
                httpHeaders.add(header.getKey(), header.getValue());
            }
        });
        return httpHeaders;
    }

    private MultiValueMap<String, String> getBody(Set<HttpPair<String, String>> body) {
        MultiValueMap<String, String> multiValueMap = new LinkedMultiValueMap<>();
        Optional.ofNullable(body).ifPresent(h -> {
            for (HttpPair<String, String> form : h) {
                multiValueMap.add(form.getKey(), form.getValue());
            }
        });
        return multiValueMap;
    }
}
