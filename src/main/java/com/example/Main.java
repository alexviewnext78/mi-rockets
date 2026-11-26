package com.example;

import com.astrobookings.rockets.domain.Rocket;
import com.astrobookings.rockets.domain.RocketRange;
import com.astrobookings.rockets.domain.RocketStatus;
import com.astrobookings.rockets.repositories.InMemoryRocketRepository;
import com.astrobookings.rockets.services.RocketService;

public class Main {
    public static void main(String[] args) {
        RocketService rocketService = new RocketService(new InMemoryRocketRepository());

        rocketService.createRocket(new Rocket("R-101", "Atlas", "SN-101", 5, RocketRange.EARTH_ORBIT, RocketStatus.ACTIVE, false));
        rocketService.createRocket(new Rocket("R-202", "Aquila", "SN-202", 9, RocketRange.MARS, RocketStatus.ACTIVE, false));

        System.out.println("All rockets:");
        rocketService.getAllRockets().forEach(System.out::println);
    }
}

