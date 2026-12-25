package org.hnit.cardemo.controller;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.hnit.cardemo.common.Result;
import org.hnit.cardemo.entity.Car;
import org.hnit.cardemo.entity.Order;
import org.hnit.cardemo.entity.Review;
import org.hnit.cardemo.entity.User;
import org.hnit.cardemo.mapper.CarMapper;
import org.hnit.cardemo.mapper.OrderMapper;
import org.hnit.cardemo.mapper.ReviewMapper;
import org.hnit.cardemo.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*", allowCredentials = "false")
public class AdminController {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private CarMapper carMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ReviewMapper reviewMapper;

    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        List<Order> orders = orderMapper.selectAll();
        List<Car> cars = carMapper.selectAll();
        List<User> users = userMapper.selectAll();
        List<Review> reviews = reviewMapper.selectAll();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalOrders", orders.size());
        stats.put("totalCars", cars.size());
        stats.put("totalUsers", users.size());
        stats.put("totalReviews", reviews.size());

        long pendingOrders = orders.stream().filter(o -> o.getStatus() == 1).count();
        long activeOrders = orders.stream().filter(o -> o.getStatus() == 2).count();
        long completedOrders = orders.stream().filter(o -> o.getStatus() == 3).count();
        stats.put("pendingOrders", pendingOrders);
        stats.put("activeOrders", activeOrders);
        stats.put("completedOrders", completedOrders);

        BigDecimal totalRevenue = orders.stream()
                .filter(o -> o.getTotalAmount() != null)
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalRevenue", totalRevenue);

        long availableCars = cars.stream().filter(c -> c.getStatus() == 0).count();
        long rentedCars = cars.stream().filter(c -> c.getStatus() == 1).count();
        stats.put("availableCars", availableCars);
        stats.put("rentedCars", rentedCars);

        return Result.success(stats);
    }

    @GetMapping("/orders")
    public Result<List<Order>> getOrders() {
        return Result.success(orderMapper.selectAll());
    }

    @PutMapping("/order/{id}/status")
    public Result<String> updateOrderStatus(@PathVariable Long id, @RequestParam Integer status) {
        orderMapper.updateStatus(id, status);
        return Result.success("状态更新成功");
    }

    @DeleteMapping("/order/{id}")
    public Result<String> deleteOrder(@PathVariable Long id) {
        orderMapper.deleteById(id);
        return Result.success("订单删除成功");
    }

    @GetMapping("/cars")
    public Result<List<Car>> getCars() {
        return Result.success(carMapper.selectAll());
    }

    @PostMapping("/car")
    public Result<String> addCar(@RequestBody Car car) {
        carMapper.insert(car);
        return Result.success("车辆添加成功");
    }

    @PutMapping("/car/{id}")
    public Result<String> updateCar(@PathVariable Long id, @RequestBody Car car) {
        car.setId(id);
        carMapper.update(car);
        return Result.success("车辆更新成功");
    }

    @DeleteMapping("/car/{id}")
    public Result<String> deleteCar(@PathVariable Long id) {
        carMapper.deleteById(id);
        return Result.success("车辆删除成功");
    }

    @GetMapping("/users")
    public Result<List<User>> getUsers() {
        List<User> users = userMapper.selectAll();
        users.forEach(u -> u.setPassword(null));
        return Result.success(users);
    }

    @PutMapping("/user/{id}/status")
    public Result<String> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        userMapper.updateStatus(id, status);
        return Result.success("用户状态更新成功");
    }

    @GetMapping("/reviews")
    public Result<List<Review>> getReviews() {
        return Result.success(reviewMapper.selectAll());
    }

    @DeleteMapping("/review/{id}")
    public Result<String> deleteReview(@PathVariable Long id) {
        reviewMapper.deleteById(id);
        return Result.success("评论删除成功");
    }
}