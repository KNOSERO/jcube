package com.ravcube.jcube.logger;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Import;

@AutoConfiguration
@ConditionalOnMissingBean(LoggerFactory.class)
@Import(LoggerConfiguration.class)
class LoggerAutoConfiguration {}
