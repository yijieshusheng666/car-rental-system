package org.hnit.cardemo.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.hnit.cardemo.common.Result;
import org.hnit.cardemo.entity.Car;
import org.hnit.cardemo.service.CarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/car")
public class CarController {

    @Autowired
    private CarService carService;

    @GetMapping
    public Result<List<Car>> getAll() {
        return Result.success(carService.getAll());
    }

    @GetMapping("/{id}")
    public Result<Car> getById(@PathVariable Long id) {
        return Result.success(carService.getById(id));
    }
}
