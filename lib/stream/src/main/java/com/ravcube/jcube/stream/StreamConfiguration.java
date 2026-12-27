package com.ravcube.jcube.stream;

import com.ravcube.jcube.pubsub.PubSubConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration(proxyBeanMethods = false)
@Import(PubSubConfiguration.class)
@ComponentScan(basePackages = "com.ravcube.jcube.stream")
public class StreamConfiguration {
}
