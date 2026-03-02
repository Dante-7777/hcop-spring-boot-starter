package com.hirisun.hcop.starter.mongo.annotation.context;

import com.hirisun.hcop.starter.mongo.annotation.FactoryContext;
import com.hirisun.hcop.starter.mongo.annotation.Modify;
import com.hirisun.hcop.starter.mongo.annotation.MongoParam;
import org.springframework.data.mongodb.core.query.BasicQuery;
import org.springframework.data.mongodb.core.query.Update;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.*;

/**
 * @author: baiMl
 * @title: ModifyMethodProcessor
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/9/20 11:04 (星期二)
 */
@Deprecated
public class ModifyMethodProcessor extends AbstractMethodProcessor<Modify> {
    @Override
    protected Object doProcessor(Method method, Object[] args, AnnotationContext<Modify> context) throws Exception {
        Parameter[] parameters = method.getParameters();
        if (args == null || args.length == 0 || parameters == null || parameters.length == 0) {
            throw new RuntimeException("文档更新参数为空，无法进行更新");
        }
        if (args.length != parameters.length) {
            throw new RuntimeException("参数个数不一致");
        }
        FactoryContext<?> factoryContext = context.getFactoryContext();
        Modify modify = context.getAnnotation();
        String[] queryName = modify.queryName();
        String[] updateName = modify.updateName();
        if (queryName.length == 0 || updateName.length == 0) {
            throw new RuntimeException("更新时，更新键和查询键都必须存在，不允许此操作！");
        }
        List<String> queryParams = new ArrayList<>(Arrays.asList(queryName));
        List<String> updateParams = new ArrayList<>(Arrays.asList(updateName));
        //先提取query
        Map<String, Object> params = new HashMap<>();
        Update update = new Update();
        for (int i = 0; i < parameters.length; i++) {
            Parameter parameter = parameters[i];
            Object arg = args[i];
            MongoParam param = parameter.getAnnotation(MongoParam.class);
            if (param == null) {
                throw new RuntimeException("@Modify更新mongodb时，每个参数都必须加" +
                        "@QueryParam来标明那些是更新条件，那些是更新数据项");
            }
            Class<?> type = parameter.getType();
            boolean basicType = isBasicType(type);
            String name = param.value();
            for (String queryParam : queryParams) {
                if (name.equals(queryParam)) {
                    if (basicType) {
                        params.put(name, arg);
                        queryParams.remove(queryParam);
                        break;
                    }
                    queryParamsConfig(params, arg, type);
                    queryParams.remove(queryParam);
                    break;
                }
            }
            if (arg == null) {
                continue;
            }
            for (String updateParam : updateParams) {
                if (updateParam.equals(name)) {
                    if (basicType) {
                        updateValue(update, arg, name);
                    } else if (type.isAssignableFrom(Map.class) && arg instanceof Map) {
                        mapToUpdate(update, (Map<String, Object>) arg);
                    } else {
                        fieldToUpdate(update, arg, type);
                    }
                    updateParams.remove(updateParam);
                    break;
                }
            }
        }
        return factoryContext.getMongoTemplate().updateMulti(new BasicQuery(elSql(modify.value(), params)), update, factoryContext.getGenericClass());
    }

    @Override
    public Class<Modify> annotation() {
        return Modify.class;
    }


}
