package com.hirisun.hcop.starter.mongo.annotation.context;

import com.hirisun.hcop.starter.mongo.annotation.FactoryContext;
import com.hirisun.hcop.starter.mongo.annotation.PageQuery;
import com.hirisun.hcop.starter.mongo.core.Paging;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.BasicQuery;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.repository.support.PageableExecutionUtils;
import org.springframework.util.StringUtils;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author: baiMl
 * @title: PageQueryMethodProcessor
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/9/21 9:18 (星期三)
 */
public class PageQueryMethodProcessor extends AbstractMethodProcessor<PageQuery> {
    @Override
    protected Page<?> doProcessor(Method method, Object[] args, AnnotationContext<PageQuery> context) throws Exception {
        Object firstArg = args[0];
        if (firstArg == null) {
            throw new RuntimeException("@PageQuery使用时需要注意，方法的第一个参数必须为Paging");
        }
        if (!(firstArg instanceof Paging)) {
            throw new RuntimeException("@PageQuery使用时需要注意，方法的第一个参数必须为Paging");
        }
        Class<?> returnType = method.getReturnType();
        if (returnType != Page.class) {
            throw new RuntimeException("@PageQuery使用时需要注意，方法的返回类型必须是：" + Page.class.getName());
        }
        PageQuery pageQuery = context.getAnnotation();
        String query = pageQuery.query();
        Paging paging = (Paging) firstArg;
        if (args.length > 1 && !StringUtils.isEmpty(query)) {
            Object[] newArg = new Object[args.length - 1];
            int idx = 0;
            Parameter[] parameters = method.getParameters();
            Parameter[] newParameters = new Parameter[newArg.length];
            for (int i = 1; i < args.length; i++) {
                newArg[idx] = args[i];
                newParameters[idx] = parameters[i];
                idx++;
            }
            Map<String,Object> params = new HashMap<>();
            extractParams(newArg, params, newParameters);
            query = elSql(query, params);
        }
        int pageNo = paging.getPageNo();
        int pageSize = paging.getPageSize();
        if (pageNo < 0) {
            pageNo = pageQuery.pageNo();
        }
        if (pageSize <= 0) {
            pageSize = pageQuery.pageSize();
        }
        FactoryContext<?> factoryContext = context.getFactoryContext();
        Class<?> queryEntityClass = factoryContext.getGenericClass();
        Type genericMethodReturnType = getGenericMethodReturnType(method);
        if (genericMethodReturnType != null) {
            queryEntityClass = (Class<?>) genericMethodReturnType;
        }
        Pageable pageable = PageRequest.of(pageNo, pageSize);

        Query basicQuery = new BasicQuery(query);
        fieldQuery(basicQuery, pageQuery.includeFields(), pageQuery.excludeFields());
        MongoTemplate mongoTemplate = factoryContext.getMongoTemplate();
        List<?> queryList = mongoTemplate.find(basicQuery.with(pageable), queryEntityClass);
        if (!queryList.isEmpty()) {
            Class<?> finalQueryEntityClass = queryEntityClass;
            Query countQuery = new BasicQuery(query);
            return PageableExecutionUtils.getPage(queryList, pageable,
                    () -> mongoTemplate.count(countQuery, finalQueryEntityClass));
        }
        return null;
    }

    @Override
    public Class<PageQuery> annotation() {
        return PageQuery.class;
    }
}
