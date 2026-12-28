package org.hnit.cardemo.controller;

import org.hnit.cardemo.common.*;
import org.hnit.cardemo.entity.*;
import org.hnit.cardemo.mapper.*;
import org.hnit.cardemo.service.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import static org.hnit.cardemo.common.ApiException.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final OrderMapper orders;
    private final CarMapper cars;
    private final UserMapper users;
    private final ReviewMapper reviews;
    private final OrderService orderService;
    private final CarService carService;
    private final Access access;

    public AdminController(OrderMapper orders, CarMapper cars, UserMapper users, ReviewMapper reviews,
                           OrderService orderService, CarService carService, Access access) {
        this.orders = orders;
        this.cars = cars;
        this.users = users;
        this.reviews = reviews;
        this.orderService = orderService;
        this.carService = carService;
        this.access = access;
    }

    @GetMapping("/stats")
    public Result<Map<String,Object>> stats() {
        List<Order> list = orders.selectAll();
        List<Car> fleet = cars.selectAll();
        Map<String,Object> stats = new HashMap<>();
        stats.put("totalOrders", list.size());
        stats.put("totalCars", fleet.size());
        stats.put("totalUsers", users.countCustomers());
        stats.put("totalReviews", reviews.selectAll(null).size());
        stats.put("pendingOrders", list.stream().filter(o -> o.status == 1).count());
        stats.put("activeOrders", list.stream().filter(o -> o.status == 2).count());
        stats.put("completedOrders", list.stream().filter(o -> o.status == 3).count());
        stats.put("cancelledOrders", list.stream().filter(o -> o.status == 4).count());
        stats.put("totalRevenue", list.stream().filter(o -> o.status == 3)
                .map(o -> o.totalAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
        stats.put("availableCars", fleet.stream().filter(c -> c.status == 0).count());
        stats.put("rentedCars", fleet.stream().filter(c -> c.status == 1).count());
        return Result.success(stats);
    }

    @GetMapping("/orders")
    public Result<List<Order>> orders() {
        return Result.success(orders.selectAll());
    }

    @PutMapping("/order/{id}/status")
    public Result<Void> changeStatus(@PathVariable long id, @RequestParam int status) {
        orderService.transition(id,status,access.user());
        return Result.success();
    }

    @GetMapping("/cars")
    public Result<List<Car>> cars() {
        return Result.success(cars.selectAll());
    }

    @PostMapping("/car")
    public Result<Long> add(@RequestBody Car car) {
        carService.save(null,car);
        return Result.success(car.id);
    }

    @PutMapping("/car/{id}")
    public Result<Void> edit(@PathVariable long id, @RequestBody Car car) {
        carService.save(id,car);
        return Result.success();
    }

    @DeleteMapping("/car/{id}")
    public Result<Void> delete(@PathVariable long id) {
        require(cars.deleteById(id) == 1,"车辆不存在");
        return Result.success();
    }

    @GetMapping("/users")
    public Result<List<User>> users() {
        return Result.success(users.selectAll());
    }

    @PutMapping("/user/{id}/status")
    public Result<Void> disable(@PathVariable long id, @RequestParam int status) {
        require((status == 1 || status == 0) && users.updateStatus(id,status) == 1, "无法修改该用户状态");
        return Result.success();
    }

    @GetMapping("/reviews")
    public Result<List<Review>> reviews() {
        return Result.success(reviews.selectAll(null));
    }

    @DeleteMapping("/review/{id}")
    public Result<Void> remove(@PathVariable long id) {
        require(reviews.deleteById(id) == 1,"评价不存在");
        return Result.success();
    }
}
