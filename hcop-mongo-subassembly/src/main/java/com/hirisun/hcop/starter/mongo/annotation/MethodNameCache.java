package com.hirisun.hcop.starter.mongo.annotation;



import com.hirisun.hcop.starter.mongo.core.IBaseMongoRepository;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;

/**
 * @author: baiMl
 * @title: MethodCache
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/9/20 9:49 (星期二)
 */
public class MethodNameCache {

    private static final MethodNameCache methodCache = new MethodNameCache();
    private static final Set<String> publicMethodNames = new HashSet<>();

    static {
        Class<IBaseMongoRepository> repositoryClass = IBaseMongoRepository.class;
        for (Method method : repositoryClass.getDeclaredMethods()) {
            publicMethodNames.add(methodKey(method));
        }
    }

    private static String methodKey(Method method) {
        return String.format("%s-%d-%d", method.getName(),
                method.getParameterCount(), method.getModifiers());
    }

    private MethodNameCache() {
    }

    public static MethodNameCache getInstance() {
        return methodCache;
    }

    public boolean isPublicMethod(Method method) {
        return publicMethodNames.contains(methodKey(method));
    }


}
