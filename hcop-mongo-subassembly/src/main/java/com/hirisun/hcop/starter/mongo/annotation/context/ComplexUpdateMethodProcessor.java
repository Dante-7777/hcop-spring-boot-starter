package com.hirisun.hcop.starter.mongo.annotation.context;

import com.hirisun.hcop.starter.mongo.annotation.ComplexUpdate;
import com.hirisun.hcop.starter.mongo.annotation.FactoryContext;
import com.hirisun.hcop.starter.mongo.annotation.MongoParam;
import com.hirisun.hcop.starter.mongo.annotation.UpdateParam;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.BasicQuery;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.util.StringUtils;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * @author: baiMl
 * @title: AddToSetMethodProcessor
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/9/23 9:41 (星期五)
 */
public class ComplexUpdateMethodProcessor extends AbstractMethodProcessor<ComplexUpdate> {
    @Override
    protected Object doProcessor(Method method, Object[] args, AnnotationContext<ComplexUpdate> context) throws Exception {
        ComplexUpdate complexUpdate = context.getAnnotation();
        String query = complexUpdate.value();
        Parameter[] parameters = method.getParameters();
        Update update = new Update();
        Object[] newArgs = new Object[args.length];
        Parameter[] newParameters = new Parameter[args.length];
        int idx = 0;
        Map<String, Object> wholeMap = new HashMap<>();
        Map<String, String> wholeSingleMap = new HashMap<>();
        for (int i = 0; i < parameters.length; i++) {
            Parameter parameter = parameters[i];
            final Object arg = args[i];
            MongoParam param = parameter.getAnnotation(MongoParam.class);
            if (param != null) {
                newArgs[idx] = arg;
                newParameters[idx] = parameter;
                idx++;
            } else {
                UpdateParam updateParam = parameter.getAnnotation(UpdateParam.class);
                if (updateParam == null) {
                    continue;
                }
                String value = updateParam.value();
                boolean wholeSign = updateParam.isWholeSign();
                if (wholeSign) {
                    wholeMap.put(value, args[i]);
                    String singleField = updateParam.signField();
                    if (StringUtils.hasText(singleField)) {
                        wholeSingleMap.put(value, singleField);
                    }
                } else {
                    if (updateParam.isAddToSetField()) {
                        updateSet(value, s -> {
                            if (arg.getClass().isArray()) {
                                Object[] data = (Object[]) arg;
                                update.addToSet(value).each(data);
                            } else if (arg instanceof List) {
                                List<?> data = (List<?>) arg;
                                update.addToSet(value).each(data);
                            } else {
                                update.addToSet(value, arg);
                            }
                        });
                    } else if (updateParam.isPull()) {
                        updateSet(value, s -> {
                            if (arg.getClass().isArray()) {
                                update.pullAll(value, (Object[]) arg);
                            } else if (arg instanceof List) {
                                List<?> list = (List<?>) arg;
                                update.pullAll(value, list.toArray(new Object[0]));
                            } else {
                                update.pull(value, arg);
                            }
                        });
                    }else if(updateParam.isEntityUp()){
                        fieldToUpdate(update, arg, parameter.getType());
                    } else {
//                        Class<?> type = parameter.getType();
//                        if (type.isAssignableFrom(Map.class) && arg instanceof Map) {
//                            mapToUpdate(update, (Map<String, Object>) arg);
//                        } else if (!isBasicType(type)) {
//                            fieldToUpdate(update, arg, type);
//                        } else {
//                            update.set(value, arg);
//                        }

                        update.set(value, arg);
                    }
                }
            }
        }
        if (newArgs.length > 0) {
            Map<String, Object> params = new HashMap<>();
            extractParams(newArgs, params, newParameters);
            query = elSql(query, params);
        }
        if (!wholeMap.isEmpty()) {
            for (Map.Entry<String, Object> entry : wholeMap.entrySet()) {
                String key = entry.getKey();
                String singleField = wholeSingleMap.get(key);
                if (singleField != null) {
                    update.set(entry.getKey() + ".$." + singleField, entry.getValue());
                } else {
                    update.set(entry.getKey() + ".$", entry.getValue());
                }

            }
        }
        FactoryContext<?> factoryContext = context.getFactoryContext();
        MongoTemplate mongoTemplate = factoryContext.getMongoTemplate();
        if (complexUpdate.upsert()) {
            return mongoTemplate.upsert(new BasicQuery(query), update, factoryContext.getGenericClass());
        }
        if (complexUpdate.multi()) {
            return mongoTemplate.updateMulti(new BasicQuery(query), update, factoryContext.getGenericClass());
        }
        return mongoTemplate.updateFirst(new BasicQuery(query), update, factoryContext.getGenericClass());
    }

    private void updateSet(String value, Consumer<String> consumer) {
        if (StringUtils.isEmpty(value)) {
            throw new RuntimeException("当字段是addToSetField时，参数名称不能为空");
        }
        consumer.accept(value);
    }


    @Override
    public Class<ComplexUpdate> annotation() {
        return ComplexUpdate.class;
    }
}
