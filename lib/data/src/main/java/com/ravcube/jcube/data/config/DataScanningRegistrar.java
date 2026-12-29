package com.ravcube.jcube.data.config;

import com.blazebit.persistence.integration.view.spring.impl.EntityViewComponentProvider;
import com.blazebit.persistence.integration.view.spring.impl.EntityViewConfigurationProducer;
import com.blazebit.persistence.view.EntityView;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.GenericBeanDefinition;
import org.springframework.boot.autoconfigure.AutoConfigurationPackages;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.EnvironmentAware;
import org.springframework.context.ResourceLoaderAware;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ResourceLoader;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.jpa.repository.config.JpaRepositoryConfigExtension;
import org.springframework.data.repository.config.AnnotationRepositoryConfigurationSource;
import org.springframework.data.repository.config.RepositoryConfigurationDelegate;
import org.springframework.data.repository.config.RepositoryConfigurationUtils;
import org.springframework.data.util.Streamable;
import org.springframework.util.ClassUtils;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

final class DataScanningRegistrar implements ImportBeanDefinitionRegistrar, EnvironmentAware, ResourceLoaderAware {

    private Environment environment;
    private ResourceLoader resourceLoader;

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
        Set<String> packages = new LinkedHashSet<>();
        BeanFactory beanFactory = (BeanFactory) registry;
        if (AutoConfigurationPackages.has(beanFactory)) {
            packages.addAll(AutoConfigurationPackages.get(beanFactory));
        }
        Binder.get(environment)
                .bind("ravcube.data.base-packages", Bindable.listOf(String.class))
                .ifBound(packages::addAll);

        registerRepositories(List.copyOf(packages), registry);
        registerViews(List.copyOf(packages), registry);
    }

    private void registerRepositories(List<String> packages, BeanDefinitionRegistry registry) {
        AnnotationRepositoryConfigurationSource source = new AnnotationRepositoryConfigurationSource(
                AnnotationMetadata.introspect(RepositoryDefaults.class), EnableJpaRepositories.class,
                resourceLoader, environment, registry, null) {
            @Override
            public Streamable<String> getBasePackages() {
                return Streamable.of(packages);
            }
        };
        JpaRepositoryConfigExtension extension = new JpaRepositoryConfigExtension();
        RepositoryConfigurationUtils.exposeRegistration(extension, registry, source);
        new RepositoryConfigurationDelegate(source, resourceLoader, environment)
                .registerRepositoriesIn(registry, extension);
    }

    private void registerViews(List<String> packages, BeanDefinitionRegistry registry) {
        EntityViewComponentProvider scanner = new EntityViewComponentProvider(List.of());
        scanner.setEnvironment(environment);
        scanner.setResourceLoader(resourceLoader);
        Set<Class<?>> views = new HashSet<>();
        Set<Class<?>> listeners = new HashSet<>();
        for (String basePackage : packages) {
            scanner.findCandidateComponents(basePackage).forEach(definition -> {
                Class<?> type = ClassUtils.resolveClassName(definition.getBeanClassName(), resourceLoader.getClassLoader());
                (type.isAnnotationPresent(EntityView.class) ? views : listeners).add(type);
            });
        }
        GenericBeanDefinition producer = new GenericBeanDefinition();
        producer.setBeanClass(EntityViewConfigurationProducer.class);
        producer.getConstructorArgumentValues().addGenericArgumentValue(views);
        producer.getConstructorArgumentValues().addGenericArgumentValue(listeners);
        registry.registerBeanDefinition("entityViewConfigurationProducer", producer);
    }

    @EnableJpaRepositories(repositoryFactoryBeanClass = BlazeRepositoryFactoryBean.class)
    private static class RepositoryDefaults {
    }
}
