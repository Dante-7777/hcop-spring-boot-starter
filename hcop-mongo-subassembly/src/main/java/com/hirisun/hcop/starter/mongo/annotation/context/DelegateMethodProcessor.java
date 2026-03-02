package com.hirisun.hcop.starter.mongo.annotation.context;



import com.hirisun.hcop.starter.mongo.annotation.FactoryContext;
import com.hirisun.hcop.starter.mongo.core.IBaseMongoRepository;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * @author: baiMl
 * @title: DelegateMethodProcessor
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 2022/9/20 9:31 (星期二)
 */
public class DelegateMethodProcessor {
    private static final WrapperProcessorInstance processorInstance = new WrapperProcessorInstance();

    private final Map<Class<? extends Annotation>, MethodProcessor<? extends Annotation>> processorMap = new HashMap<>(16);

    private DelegateMethodProcessor() {
    }

    public static DelegateMethodProcessor getInstance() {
        if (processorInstance.getProcessor() == null) {
            synchronized (processorInstance) {
                if (processorInstance.getProcessor() == null) {
                    DelegateMethodProcessor processor = new DelegateMethodProcessor();
                    processor.registryProcessor();
                    processorInstance.setProcessor(processor);
                }
            }
        }
        return processorInstance.getProcessor();
    }

    public Object doExecute(Method method,
                            Object[] args,
                            FactoryContext<?> context,
                            IBaseMongoRepository<Object, Object> mongoService)
            throws Exception {
        for (Map.Entry<Class<? extends Annotation>, MethodProcessor<? extends Annotation>> entry : processorMap.entrySet()) {
            Class<? extends Annotation> annotation = entry.getKey();
            MethodProcessor<? extends Annotation> processor = entry.getValue();
            if (method.isAnnotationPresent(annotation)) {
                return processor.processor(method, args, context, annotation);
            }
        }
        return method.invoke(mongoService, args);
    }

    private void registryProcessor() {
        register(new QueryMultiMethodProcessor());
        register(new QueryOneMethodProcessor());
        register(new RemoveMethodProcessor());
        register(new ModifyMethodProcessor());
        register(new NativeUpdateMethodProcessor());
        register(new PageQueryMethodProcessor());
        register(new ExistsDocMethodProcessor());
        register(new ComplexUpdateMethodProcessor());
    }

    private void register(MethodProcessor<? extends Annotation> processor) {
        processorMap.put(processor.annotation(), processor);
    }


    private static class WrapperProcessorInstance {
        private DelegateMethodProcessor processor;

        public void setProcessor(DelegateMethodProcessor processor) {
            this.processor = processor;
        }

        public DelegateMethodProcessor getProcessor() {
            return processor;
        }
    }

}
