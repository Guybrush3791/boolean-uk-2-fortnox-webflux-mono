package org.booleanuk.demo.controller;

import org.booleanuk.demo.model.dto.RestaurantDto;
import org.booleanuk.demo.model.jpa.Restaurant;
import org.booleanuk.demo.model.service.RestaurantService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;


import java.time.Duration;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("api/restaurant")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {

        this.restaurantService = restaurantService;
    }

    @GetMapping
    public Mono<List<Restaurant>> getAllRestaurant() {

        return Mono.fromCallable(() -> restaurantService.findAll())
                .subscribeOn(Schedulers.boundedElastic());
    }

    @PostMapping
    public Mono<Restaurant> addRestaurant(@RequestBody RestaurantDto restaurantDto) {

        return Mono.fromCallable(() -> restaurantService.create(restaurantDto))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @PutMapping("/{id}/open")
    public Mono<ResponseEntity<Void>> toggleRestaurantOpen(@PathVariable int id) {

        return Mono.fromCallable(() -> {
            Optional<Restaurant> restaurantOpt = restaurantService.findById(id);
            if (restaurantOpt.isEmpty())
                return ResponseEntity.notFound().<Void>build();

            Restaurant restaurant = restaurantOpt.get();
            restaurant.setOpen(!restaurant.isOpen());
            restaurantService.create(restaurant);

            return ResponseEntity.ok().<Void>build();
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @GetMapping("/{id}/open")
    public Mono<ResponseEntity<Restaurant>> waitForRestaurantOpen(@PathVariable int id) {

        return Mono.fromCallable(() -> restaurantService.findById(id))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(restaurantOpt -> {

                    if (restaurantOpt.isEmpty())
                        return Mono.just(ResponseEntity.notFound().<Restaurant>build());

                    Restaurant restaurant = restaurantOpt.get();

                    if (restaurant.isOpen())
                        return Mono.just(ResponseEntity.ok(restaurant));

                    return pollUntilOpen(id)
                            .timeout(Duration.ofMinutes(2))
                            .map(ResponseEntity::ok)
                            ;
                });
    }

    private Mono<Restaurant> pollUntilOpen(int id) {

        return Mono.fromCallable(() -> restaurantService.findById(id))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(restaurantOpt -> {

                    Restaurant restaurant = restaurantOpt.get();

                    if (restaurant.isOpen())
                        return Mono.just(restaurant);
                    else
                        return Mono.delay(Duration.ofSeconds(1))
                                .then(pollUntilOpen(id));
                });
    }
}
