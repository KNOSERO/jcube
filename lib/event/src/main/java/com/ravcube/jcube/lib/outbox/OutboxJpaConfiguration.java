package com.ravcube.jcube.lib.outbox;

import java.lang.reflect.Method;
import lombok.RequiredArgsConstructor;
import org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy;
import org.hibernate.boot.model.naming.Identifier;
import org.hibernate.engine.jdbc.env.spi.JdbcEnvironment;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.env.Environment;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.util.ClassUtils;
import org.springframework.util.ReflectionUtils;

@Configuration(proxyBeanMethods = false)
@Import(OutboxJpaConfiguration.OutboxEntityScanRegistrar.class)
final class OutboxJpaConfiguration {

    @Bean
    static BeanPostProcessor outboxNamingStrategy(Environment environment) {
        OutboxPhysicalNamingStrategy strategy = new OutboxPhysicalNamingStrategy(OutboxTables.from(environment));
        return new BeanPostProcessor() {
            @Override
            public Object postProcessBeforeInitialization(Object bean, String beanName) {
                if (bean instanceof LocalContainerEntityManagerFactoryBean factory) {
                    factory.getJpaPropertyMap().put("hibernate.physical_naming_strategy", strategy);
                }
                return bean;
            }
        };
    }

    static final class OutboxEntityScanRegistrar implements ImportBeanDefinitionRegistrar {

        @Override
        public void registerBeanDefinitions(AnnotationMetadata metadata, BeanDefinitionRegistry registry) {
            ClassLoader loader = getClass().getClassLoader();
            String packagesClass = ClassUtils.isPresent(
                    "org.springframework.boot.persistence.autoconfigure.EntityScanPackages", loader)
                    ? "org.springframework.boot.persistence.autoconfigure.EntityScanPackages"
                    : "org.springframework.boot.autoconfigure.domain.EntityScanPackages";
            Class<?> packages = ClassUtils.resolveClassName(packagesClass, loader);
            Method register = ReflectionUtils.findMethod(packages, "register", BeanDefinitionRegistry.class, String[].class);
            if (register == null) {
                throw new IllegalStateException("Spring Boot nie udostępnia rejestracji pakietów encji");
            }
            ReflectionUtils.invokeMethod(register, null, registry,
                    new String[]{OutboxEventEntity.class.getPackageName()});
        }
    }

    @RequiredArgsConstructor
    private static final class OutboxPhysicalNamingStrategy extends CamelCaseToUnderscoresNamingStrategy {

        private static final String SCHEMA_MARKER = "ravcube_outbox_schema";
        private static final String EVENT_TABLE_MARKER = "ravcube_event_outbox";
        private static final String ATTEMPT_TABLE_MARKER = "ravcube_event_outbox_attempt";

        private final OutboxTables tables;

        @Override
        public Identifier toPhysicalSchemaName(Identifier name, JdbcEnvironment jdbcEnvironment) {
            if (name != null && SCHEMA_MARKER.equals(name.getText())) {
                return Identifier.toIdentifier(tables.schema(), name.isQuoted());
            }
            return super.toPhysicalSchemaName(name, jdbcEnvironment);
        }

        @Override
        public Identifier toPhysicalTableName(Identifier name, JdbcEnvironment jdbcEnvironment) {
            if (name == null) return super.toPhysicalTableName(null, jdbcEnvironment);
            return switch (name.getText()) {
                case EVENT_TABLE_MARKER -> Identifier.toIdentifier(tables.events(), name.isQuoted());
                case ATTEMPT_TABLE_MARKER -> Identifier.toIdentifier(tables.attempts(), name.isQuoted());
                default -> super.toPhysicalTableName(name, jdbcEnvironment);
            };
        }

    }
}
