package org.hnit.cardemo.service;

import org.hnit.cardemo.common.*;
import org.hnit.cardemo.entity.*;
import org.hnit.cardemo.mapper.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import static org.hnit.cardemo.common.ApiException.*;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.UUID;

@Service
public class CarService {
    private final CarMapper cars;
    private final OrderMapper orders;

    public CarService(CarMapper cars, OrderMapper orders) {
        this.cars = cars;
        this.orders = orders;
    }

    public List<Car> available(LocalDateTime start, LocalDateTime end) {
        if (start == null && end == null) return cars.selectAll().stream().filter(c -> c.status == 0).toList();
        OrderService.days(start,end);
        return cars.available(start,end);
    }

    public Car get(String key) {
        Car car = key.matches("[0-9]{1,18}") ? cars.selectById(Long.parseLong(key)) : cars.selectByKey(key);
        if (car == null) throw new ApiException(404,"车辆不存在或已下架");
        return car;
    }

    @Transactional
    public void save(Long id, Car car) {
        require(validText(car.brand,30) && validText(car.model,50) && validText(car.plateNumber,20)
                && validText(car.engine,30) && validText(car.color,20) && validText(car.description,200),
                "请检查车辆基本信息");
        require(car.dailyPrice != null && car.dailyPrice.signum()>0 && car.dailyPrice.scale()<=2 &&
                car.dailyPrice.compareTo(BigDecimal.valueOf(99999))<=0, "请填写有效日租金");
        require(car.seats != null && List.of(2,5,7,9).contains(car.seats)
                && car.category != null && List.of("经济型","SUV","MPV","豪华型","商务型").contains(car.category)
                && car.transmission != null && List.of("自动挡","手动挡").contains(car.transmission), "车辆参数无效");
        if (car.imageUrl == null || car.imageUrl.isBlank()) car.imageUrl = "image/car-economy.svg";
        require(validText(car.imageUrl,200) && car.imageUrl.matches("image/(cars/)?[a-zA-Z0-9_-]+[.](svg|webp|jpg|png)")
                && getClass().getResource("/static/"+car.imageUrl) != null,"请使用项目中已有的图片路径");
        require(car.status != null && car.status >= 0 && car.status <= 2, "车辆状态无效");
        car.id = id;
        if (id == null) {
            require(car.status != 1,"请通过取车流程更新出租状态");
            car.carKey = UUID.randomUUID().toString();
            cars.insert(car);
        } else {
            Car old = cars.lock(id);
            require(old != null, "车辆不存在");
            require((car.status == 1) == (old.status == 1), "请通过订单取还车更新出租状态");
            if (orders.history(id) > 0) {
                require(old.plateNumber.equals(car.plateNumber) && old.model.equals(car.model) &&
                        old.brand.equals(car.brand), "车辆已有订单，无法变更车牌、型号或品牌");
            }
            if (car.status == 2) require(orders.active(id) == 0, "车辆有未完成订单，无法停用");
            cars.update(car);
        }
    }
}
