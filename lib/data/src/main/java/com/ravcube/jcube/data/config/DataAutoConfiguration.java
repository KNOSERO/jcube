package com.ravcube.jcube.data.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Import;

import javax.sql.DataSource;

@AutoConfiguration(
        afterName = {"org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration",
                "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration"},
        beforeName = {"org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration",
                "org.springframework.boot.data.jpa.autoconfigure.DataJpaRepositoriesAutoConfiguration"})
@ConditionalOnBean(DataSource.class)
@ConditionalOnClass(name = {
        "org.springframework.data.jpa.repository.JpaRepository",
        "org.springframework.data.envers.repository.support.EnversRevisionRepositoryImpl",
        "org.hibernate.envers.Audited",
        "com.querydsl.jpa.JPQLSerializer",
        "com.blazebit.persistence.integration.view.spring.impl.EntityViewComponentProvider"
})
@Import(BlazeConfig.class)
class DataAutoConfiguration {}
