package com.hirisun.hcop.starter.mongo.annotation;

import com.hirisun.hcop.tools.utils.ReflectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;

/**
 * @author: baiMl
 * @title: MongoProxy
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 9/16/2022 10:05 AM(Friday)
 */
public class MongoProxy<T> implements InvocationHandler, Serializable {
    private static final long serialVersionUID = -7353316748514662948L;
    private final Logger logger = LoggerFactory.getLogger(MongoProxy.class);
    private final ProxyMethod<T> proxyMethod;

    public MongoProxy(FactoryContext<T> context) {
        this.proxyMethod = new ProxyMethod<>(context);
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        Object result;
        if (Object.class.equals(method.getDeclaringClass())) {
            result = method.invoke(this, args);
        } else if (ReflectUtils.isDefaultMethod(method)) {
            result = ReflectUtils.invokeDefaultMethod(proxy, method, args);
        } else {
            /**
             * user invoke handler
             */
            if (logger.isDebugEnabled()) {
                logger.debug("MongoProxy.invoke begin ....");
                logger.debug("================================================");
                logger.debug("invoke interface name={}", proxy.getClass().getInterfaces()[0].getName());
                logger.debug("invoke method name={}", method.getName());
                logger.debug("invoke method args={}", args);
            }
            result = proxyMethod.execute(method, args);
            if (logger.isDebugEnabled()) {
                logger.debug("MongoProxy.invoke end ....");
                logger.debug("================================================");
                logger.debug("invoke method result={}", result);
            }
        }
        return result;
    }

}
