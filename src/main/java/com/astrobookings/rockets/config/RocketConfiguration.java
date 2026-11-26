package com.astrobookings.rockets.config;

import com.astrobookings.rockets.repositories.InMemoryRocketRepository;
import com.astrobookings.rockets.repositories.RocketRepository;
import com.astrobookings.rockets.services.RocketService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RocketConfiguration {
    @Bean
    public RocketRepository rocketRepository() {
        return new InMemoryRocketRepository();
    }

    @Bean
    public RocketService rocketService(RocketRepository rocketRepository) {
        return new RocketService(rocketRepository);
    }
}
