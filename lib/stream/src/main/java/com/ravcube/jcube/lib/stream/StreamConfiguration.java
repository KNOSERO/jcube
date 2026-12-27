package com.ravcube.jcube.lib.stream;

import com.ravcube.jcube.lib.pubsub.PubSubConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration(proxyBeanMethods = false)
@Import(PubSubConfiguration.class)
@ComponentScan(basePackages = "com.ravcube.jcube.lib.stream")
public class StreamConfiguration {
}
