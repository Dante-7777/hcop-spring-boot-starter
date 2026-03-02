package com.hirisun.hcop.starter.mongo.annotation;

import com.hirisun.hcop.starter.mongo.core.IBaseMongoRepository;
import org.springframework.beans.factory.annotation.AnnotatedBeanDefinition;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.BeanDefinitionHolder;
import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.BeanDefinitionReaderUtils;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.context.EnvironmentAware;
import org.springframework.context.ResourceLoaderAware;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.annotation.AnnotationAttributes;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ResourceLoader;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.util.ClassUtils;
import org.springframework.util.StringUtils;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * @author: baiMl
 * @title: MongoRepositoryRegistrar
 * @projectName: 海联技术中台V2.0
 * @depart 软件事业部
 * @description:
 * @date: 9/16/2022 9:15 AM(Friday)
 */
public class MongoRepositoryRegistrar implements ImportBeanDefinitionRegistrar, ResourceLoaderAware, EnvironmentAware {
    private ResourceLoader resourceLoader;
    private Environment environment;

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    @Override
    public void setResourceLoader(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    @Override
    public void registerBeanDefinitions(AnnotationMetadata metadata, BeanDefinitionRegistry registry) {
        AnnotationAttributes attrs = AnnotationAttributes
                .fromMap(metadata.getAnnotationAttributes(EnableMongoRepository.class.getName()));
        if(attrs == null){
            return;
        }
        boolean enable = attrs.getBoolean("enable");
        if (!enable) {
            return;
        }
        Set<String> scanBasePackages = getScanBasePackages(attrs, metadata);
        if (scanBasePackages.isEmpty()) {
            return;
        }
        ClassPathScanningCandidateComponentProvider scanner = this.getScanner();
        scanner.setResourceLoader(this.resourceLoader);
        AnnotationTypeFilter annotationTypeFilter = new AnnotationTypeFilter(MongoRepository.class);
        scanner.addIncludeFilter(annotationTypeFilter);
        for (String basePackage : scanBasePackages) {
            Set<BeanDefinition> candidateComponents = scanner.findCandidateComponents(basePackage);
            for (BeanDefinition candidateComponent : candidateComponents) {
                if (candidateComponent instanceof AnnotatedBeanDefinition) {
                    AnnotatedBeanDefinition beanDefinition = (AnnotatedBeanDefinition) candidateComponent;
                    AnnotationMetadata annotationMetadata = beanDefinition.getMetadata();
                    String className = annotationMetadata.getClassName();
                    BeanDefinitionBuilder definitionBuilder = BeanDefinitionBuilder.genericBeanDefinition(MongoRepositoryFactoryBean.class);
                    try {
                        Class<?> beanClass = Objects.requireNonNull(resourceLoader.getClassLoader()).loadClass(className);
                        Class<?>[] interfaces = beanClass.getInterfaces();
                        if (interfaces.length == 0) {
                            throw new RuntimeException("Repository must implement interface");
                        }
                        Class<?> targetInterface = null;
                        for (Class<?> anInterface : interfaces) {
                            if (anInterface.isAssignableFrom(IBaseMongoRepository.class)) {
                                targetInterface = anInterface;
                                break;
                            }
                        }
                        if (targetInterface == null) {
                            throw new RuntimeException(className + " is error,mongodb repository type is error，" +
                                    "all repository must implement IBaseMongoRepository");
                        }
                        Type genericType = getSuperClassGenericType(beanClass);
                        if (genericType == null) {
                            throw new RuntimeException(targetInterface.getName() + " is error,get generic entity class is empty!！");
                        }
                        definitionBuilder.addPropertyValue("targetGeneric", genericType.getTypeName());
                    } catch (ClassNotFoundException e) {
                        e.printStackTrace();
                        throw new RuntimeException(e);
                    }
                    definitionBuilder.addPropertyValue("type", className);
                    definitionBuilder.setAutowireMode(AbstractBeanDefinition.AUTOWIRE_BY_TYPE);
                    AbstractBeanDefinition definition = definitionBuilder.getBeanDefinition();
                    definition.getConstructorArgumentValues().addIndexedArgumentValue(0, resourceLoader);
                    BeanDefinitionHolder holder = new BeanDefinitionHolder(definition, className);
                    BeanDefinitionReaderUtils.registerBeanDefinition(holder, registry);
                }
            }
        }
    }

    private Type getSuperClassGenericType(final Class<?> clazz) {
        Type[] genericInterfaces = clazz.getGenericInterfaces();
        if(genericInterfaces.length == 0){
            return null;
        }
        Type genericInterface = genericInterfaces[0];
        return ((ParameterizedType) genericInterface).getActualTypeArguments()[0];
    }

    private Set<String> getScanBasePackages(AnnotationAttributes attrs, AnnotationMetadata metadata) {
        Set<String> basePackages = new HashSet<>();
        String[] values = attrs.getStringArray("value");
        if (values.length > 0) {
            for (String value : values) {
                if (StringUtils.hasText(value)) {
                    basePackages.add(value);
                }
            }
        }
        String[] packages = attrs.getStringArray("basePackages");
        if (packages.length > 0) {
            for (String value : packages) {
                if (StringUtils.hasText(value)) {
                    basePackages.add(value);
                }
            }
        }
        Class<?>[] basePackageClasses = attrs.getClassArray("basePackageClasses");
        if (basePackageClasses.length > 0) {
            for (Class<?> basePackageClass : basePackageClasses) {
                String packageName = ClassUtils.getPackageName(basePackageClass);
                if (StringUtils.hasText(packageName)) {
                    basePackages.add(packageName);
                }
            }
        }

        if (basePackages.isEmpty()) {
            basePackages.add(ClassUtils.getPackageName(metadata.getClassName()));
        }
        return basePackages;
    }

    private ClassPathScanningCandidateComponentProvider getScanner() {
        return new ClassPathScanningCandidateComponentProvider(false, this.environment) {
            protected boolean isCandidateComponent(AnnotatedBeanDefinition beanDefinition) {
                boolean isCandidate = false;
                if (beanDefinition.getMetadata().isIndependent() && !beanDefinition.getMetadata().isAnnotation()) {
                    isCandidate = true;
                }

                return isCandidate;
            }
        };
    }
}
