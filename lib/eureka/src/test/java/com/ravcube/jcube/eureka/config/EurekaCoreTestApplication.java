package com.ravcube.jcube.eureka.config;

import com.ravcube.jcube.eureka.client.TestClient;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@EnableFeignClients(basePackageClasses = TestClient.class)
@SpringBootApplication(scanBasePackages = "com.ravcube.jcube.eureka")
public class EurekaCoreTestApplication {
}
