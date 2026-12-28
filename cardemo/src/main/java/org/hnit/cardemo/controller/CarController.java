package org.hnit.cardemo.controller;

import org.hnit.cardemo.common.*;
import org.hnit.cardemo.entity.*;
import org.hnit.cardemo.mapper.*;
import org.hnit.cardemo.service.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import static org.hnit.cardemo.common.ApiException.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api")
public class CarController {
    private final CarService service;
    private final CarMapper cars;

    public CarController(CarService service, CarMapper cars) {
        this.service = service;
        this.cars = cars;
    }

    @GetMapping("/car")
    public Result<List<Car>> getAll(@RequestParam(required=false) LocalDateTime start,
                                    @RequestParam(required=false) LocalDateTime end) {
        List<Car> list = service.available(start,end);
        list.forEach(car -> car.plateNumber = null);
        return Result.success(list);
    }

    @GetMapping("/car/{key}")
    public Result<Car> detail(@PathVariable String key) {
        Car car = service.get(key);
        car.plateNumber = null;
        return Result.success(car);
    }

    @GetMapping("/store")
    public Result<List<Store>> stores() {
        return Result.success(cars.stores());
    }
}
