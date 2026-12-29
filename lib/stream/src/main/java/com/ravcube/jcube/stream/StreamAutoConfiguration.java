package com.ravcube.jcube.stream;

import com.ravcube.jcube.pubsub.PubSubConfiguration;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Import;

@AutoConfiguration
@Import({PubSubConfiguration.class, StreamConfiguration.class})
class StreamAutoConfiguration {}
