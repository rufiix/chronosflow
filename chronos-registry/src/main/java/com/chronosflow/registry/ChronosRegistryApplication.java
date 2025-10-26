package com.chronosflow.registry;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class ChronosRegistryApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChronosRegistryApplication.class, args);
    }

}
