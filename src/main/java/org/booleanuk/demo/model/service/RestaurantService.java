package org.booleanuk.demo.model.service;

import org.booleanuk.demo.model.dto.RestaurantDto;
import org.booleanuk.demo.model.jpa.Restaurant;
import org.booleanuk.demo.model.repo.RestaurantRepo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RestaurantService {

    private final RestaurantRepo restaurantRepo;

    public RestaurantService(RestaurantRepo restaurantRepo) {

        this.restaurantRepo = restaurantRepo;
    }

    public List<Restaurant> findAll() {

        return restaurantRepo.findAll();
    }

    public Optional<Restaurant> findById(int id) {

        return restaurantRepo.findById(id);
    }

    public Restaurant create(RestaurantDto restaurantDto) {

        return create(
            Restaurant.builder()
                .name(restaurantDto.getName())
                .street(restaurantDto.getStreet())
                .open(false)
            .build()
        );
    }
    public Restaurant create(Restaurant restaurant) {

        return restaurantRepo.save(restaurant);
    }
}
