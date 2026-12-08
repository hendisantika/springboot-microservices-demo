package com.hendisantika.microservices.profilemicroserviceconsumer;

import com.hendisantika.microservices.profilemicroserviceconsumer.repository.ProfileRepository;
import com.hendisantika.microservices.profilemicroserviceconsumer.repository.RemoteProfileRepository;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
@EnableDiscoveryClient
public class ProfileMicroserviceConsumerApplication {
    public static final String PROFILES_SERVICE_URL = "http://profiles-microservice-producer";

    public static void main(String[] args) {
        SpringApplication.run(ProfileMicroserviceConsumerApplication.class, args);
    }

    @Bean
    @LoadBalanced
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    public ProfileRepository profileRepository(RestTemplate restTemplate) {
        return new RemoteProfileRepository(restTemplate, PROFILES_SERVICE_URL);
    }

}
