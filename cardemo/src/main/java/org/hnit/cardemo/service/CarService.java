package org.hnit.cardemo.service;

import java.util.List;

import org.hnit.cardemo.entity.Car;

public interface CarService {
    List<Car> getAll();
    Car getById(Long id);
}
