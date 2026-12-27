package com.ravcube.jcube.data.config;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.AutoConfigurationPackage;

@SpringBootApplication(scanBasePackages = "com.ravcube.jcube.data")
@AutoConfigurationPackage(basePackages = "com.ravcube.jcube.data.entity")
public class TestApplication {
}
