package com.hirisun.hcop.http.transfer.api;

import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.Map;
import java.util.Set;

/**
 * @author: baiMl
 * @title: HttpRemotingCall
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description: M1 http远程调用提供的统一接口，不管是使用REST、OKHTTP、HTTPCLIENT
 * @date: 2022/6/9 16:20
 */
public interface HttpRemotingCall {

    /**
     * DELETE方法调用(返回对应的Class类型)
     *
     * @param headers http header参数信息
     * @param query   查询参数封装对象
     * @param uri     请求的uri信息，如果配置了默认地址，这里就可以不给或者给地址之外的uri信息，比如/api/get/user,
     *                但是也可以配置全量的，比如http://192.168.10.157:1321/key/rsa/public，配置这个地址以后将会覆盖默认配置
     *                的地址
     * @param target  期望返回的目标class类型，如果是泛型引用类型，比如Result<User>，那么只会封装Result，不会封装User，User将作为ListMap返回
     * @param <T>     期望返回的类型
     * @return 返回DELETE调用结果
     * @throws Exception 抛出异常
     */
    <T> T deleteCall(Set<HttpPair<String, String>> headers, Map<String, String> query, String uri, Class<T> target) throws Exception;

    /**
     * DELETE方法调用(返回指定的引用类型)
     *
     * @param headers   http header参数信息
     * @param query     查询参数封装对象
     * @param uri       请求的uri信息，如果配置了默认地址，这里就可以不给或者给地址之外的uri信息，比如/api/get/user,
     *                  但是也可以配置全量的，比如http://192.168.10.157:1321/key/rsa/public，配置这个地址以后将会覆盖默认配置
     *                  的地址
     * @param reference 期望返回的目标引用类型，比如Result<User>，会将其封装成对象类型,传入参数为：new TypeReference<Result<User>>() {
     *                  }
     * @param <T>       期望返回的类型
     * @return 返回DELETE调用结果
     * @throws Exception 抛出异常
     */
    <T> T deleteCall(Set<HttpPair<String, String>> headers, Map<String, String> query, String uri, TypeReference<T> reference) throws Exception;

    /**
     * GET方法调用(返回对应的Class类型)
     *
     * @param headers http header参数信息
     * @param query   查询参数封装对象
     * @param uri     请求的uri信息，如果配置了默认地址，这里就可以不给或者给地址之外的uri信息，比如/api/get/user,
     *                但是也可以配置全量的，比如http://192.168.10.157:1321/key/rsa/public，配置这个地址以后将会覆盖默认配置
     *                的地址
     * @param target  期望返回的目标class类型，如果是泛型引用类型，比如Result<User>，那么只会封装Result，不会封装User，User将作为ListMap返回
     * @param <T>     期望返回的类型
     * @return 返回DELETE调用结果
     * @throws Exception 抛出异常
     */
    <T> T getCall(Set<HttpPair<String, String>> headers, Map<String, String> query, String uri, Class<T> target) throws Exception;

    /**
     * GET方法调用(返回指定的引用类型)
     *
     * @param headers   http header参数信息
     * @param query     查询参数封装对象
     * @param uri       请求的uri信息，如果配置了默认地址，这里就可以不给或者给地址之外的uri信息，比如/api/get/user,
     *                  但是也可以配置全量的，比如http://192.168.10.157:1321/key/rsa/public，配置这个地址以后将会覆盖默认配置
     *                  的地址
     * @param reference 期望返回的目标引用类型，比如Result<User>，会将其封装成对象类型,传入参数为：new TypeReference<Result<User>>() {
     *                  }
     * @param <T>       期望返回的类型
     * @return 返回DELETE调用结果
     * @throws Exception 抛出异常
     */
    <T> T getCall(Set<HttpPair<String, String>> headers,
                  Map<String, String> query,
                  String uri,
                  TypeReference<T> reference) throws Exception;

    /**
     * PUT方法调用(返回对应的Class类型)
     *
     * @param headers  http header参数信息
     * @param body     PUT 报文体中的参数信息，一般用于表单提交的方式传入
     * @param jsonBody 报文体中以json对象的形式传入，body和jsonBody传入一个即可
     * @param uri      请求的uri信息，如果配置了默认地址，这里就可以不给或者给地址之外的uri信息，比如/api/get/user,
     *                 但是也可以配置全量的，比如http://192.168.10.157:1321/key/rsa/public，配置这个地址以后将会覆盖默认配置
     *                 的地址
     * @param target   期望返回的目标class类型，如果是泛型引用类型，比如Result<User>，那么只会封装Result，不会封装User，User将作为ListMap返回
     * @param <T>      期望返回的类型
     * @return 返回DELETE调用结果
     * @throws Exception 抛出异常
     */
    <T> T putCall(Set<HttpPair<String, String>> headers, Set<HttpPair<String, String>> body, JSONObject jsonBody, String uri, Class<T> target) throws Exception;

    /**
     * PUT方法调用(返回指定的引用类型)
     *
     * @param headers   http header参数信息
     * @param body      PUT 报文体中的参数信息，一般用于表单提交的方式传入
     * @param jsonBody  报文体中以json对象的形式传入，body和jsonBody传入一个即可
     * @param uri       请求的uri信息，如果配置了默认地址，这里就可以不给或者给地址之外的uri信息，比如/api/get/user,
     *                  但是也可以配置全量的，比如http://192.168.10.157:1321/key/rsa/public，配置这个地址以后将会覆盖默认配置
     *                  的地址
     * @param reference 期望返回的目标引用类型，比如Result<User>，会将其封装成对象类型,传入参数为：new TypeReference<Result<User>>() {
     *                  *                  }
     * @param <T>       期望返回的类型
     * @return 返回DELETE调用结果
     * @throws Exception 抛出异常
     */
    <T> T putCall(Set<HttpPair<String, String>> headers, Set<HttpPair<String, String>> body, JSONObject jsonBody, String uri, TypeReference<T> reference) throws Exception;

    /**
     * PATCH方法调用(返回对应的Class类型)
     *
     * @param headers  http header参数信息
     * @param body     PUT 报文体中的参数信息，一般用于表单提交的方式传入
     * @param jsonBody 报文体中以json对象的形式传入，body和jsonBody传入一个即可
     * @param uri      请求的uri信息，如果配置了默认地址，这里就可以不给或者给地址之外的uri信息，比如/api/get/user,
     *                 但是也可以配置全量的，比如http://192.168.10.157:1321/key/rsa/public，配置这个地址以后将会覆盖默认配置
     *                 的地址
     * @param target   期望返回的目标class类型，如果是泛型引用类型，比如Result<User>，那么只会封装Result，不会封装User，User将作为ListMap返回
     * @param <T>      期望返回的类型
     * @return 返回DELETE调用结果
     * @throws Exception 抛出异常
     */
    <T> T patchCall(Set<HttpPair<String, String>> headers, Set<HttpPair<String, String>> body, JSONObject jsonBody, String uri, Class<T> target) throws Exception;

    /**
     * PATCH方法调用(返回指定的引用类型)
     *
     * @param headers   http header参数信息
     * @param body      PUT 报文体中的参数信息，一般用于表单提交的方式传入
     * @param jsonBody  报文体中以json对象的形式传入，body和jsonBody传入一个即可
     * @param uri       请求的uri信息，如果配置了默认地址，这里就可以不给或者给地址之外的uri信息，比如/api/get/user,
     *                  但是也可以配置全量的，比如http://192.168.10.157:1321/key/rsa/public，配置这个地址以后将会覆盖默认配置
     *                  的地址
     * @param reference 期望返回的目标引用类型，比如Result<User>，会将其封装成对象类型,传入参数为：new TypeReference<Result<User>>() {
     *                  *                  }
     * @param <T>       期望返回的类型
     * @return 返回DELETE调用结果
     * @throws Exception 抛出异常
     */
    <T> T patchCall(Set<HttpPair<String, String>> headers, Set<HttpPair<String, String>> body, JSONObject jsonBody, String uri, TypeReference<T> reference) throws Exception;

    /**
     * POST方法调用(返回对应的Class类型)
     *
     * @param headers  http header参数信息
     * @param body     PUT 报文体中的参数信息，一般用于表单提交的方式传入
     * @param jsonBody 报文体中以json对象的形式传入，body和jsonBody传入一个即可
     * @param uri      请求的uri信息，如果配置了默认地址，这里就可以不给或者给地址之外的uri信息，比如/api/get/user,
     *                 但是也可以配置全量的，比如http://192.168.10.157:1321/key/rsa/public，配置这个地址以后将会覆盖默认配置
     *                 的地址
     * @param target   期望返回的目标class类型，如果是泛型引用类型，比如Result<User>，那么只会封装Result，不会封装User，User将作为ListMap返回
     * @param <T>      期望返回的类型
     * @return 返回DELETE调用结果
     * @throws Exception 抛出异常
     */
    <T> T postCall(Set<HttpPair<String, String>> headers, Set<HttpPair<String, String>> body, JSONObject jsonBody, String uri, Class<T> target) throws Exception;

    /**
     * PATCH方法调用(返回指定的引用类型)
     *
     * @param headers   http header参数信息
     * @param body      PUT 报文体中的参数信息，一般用于表单提交的方式传入
     * @param jsonBody  报文体中以json对象的形式传入，body和jsonBody传入一个即可
     * @param uri       请求的uri信息，如果配置了默认地址，这里就可以不给或者给地址之外的uri信息，比如/api/get/user,
     *                  但是也可以配置全量的，比如http://192.168.10.157:1321/key/rsa/public，配置这个地址以后将会覆盖默认配置
     *                  的地址
     * @param reference 期望返回的目标引用类型，比如Result<User>，会将其封装成对象类型,传入参数为：new TypeReference<Result<User>>() {
     *                  *                  }
     * @param <T>       期望返回的类型
     * @return 返回DELETE调用结果
     * @throws Exception 抛出异常
     */
    <T> T postCall(Set<HttpPair<String, String>> headers, Set<HttpPair<String, String>> body, JSONObject jsonBody, String uri, TypeReference<T> reference) throws Exception;


}
