package org.hnit.cardemo.service.impl;

import java.util.List;

import org.hnit.cardemo.entity.Car;
import org.hnit.cardemo.mapper.CarMapper;
import org.hnit.cardemo.service.CarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CarServiceImpl implements CarService {

    @Autowired
    private CarMapper carMapper;

    @Override
    public List<Car> getAll() {
        return carMapper.selectAll();
    }

    @Override
    public Car getById(Long id) {
        return carMapper.selectById(id);
    }
}
