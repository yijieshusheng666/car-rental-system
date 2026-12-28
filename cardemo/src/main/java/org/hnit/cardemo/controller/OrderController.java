package org.hnit.cardemo.controller;

import org.hnit.cardemo.common.*;
import org.hnit.cardemo.entity.*;
import org.hnit.cardemo.mapper.*;
import org.hnit.cardemo.service.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import static org.hnit.cardemo.common.ApiException.*;

@RestController
@RequestMapping("/api/order")
public class OrderController {
    private final OrderMapper orders;
    private final OrderService service;
    private final Access access;

    public OrderController(OrderMapper orders, OrderService service, Access access) {
        this.orders = orders;
        this.service = service;
        this.access = access;
    }

    @PostMapping("/create")
    public Result<Order> create(@RequestBody Order order) {
        return Result.success(service.create(order,access.user().id));
    }

    @GetMapping({"", "/user/{userId}"})
    public Result<List<Order>> mine(@PathVariable(required=false) Long userId) {
        User user = access.user();
        if (userId != null) access.owner(userId);
        return Result.success(orders.selectByUserId(user.id));
    }

    @GetMapping("/{id}")
    public Result<Order> detail(@PathVariable long id) {
        User user = access.user();
        Order order = orders.selectById(id);
        if (order == null || !user.id.equals(order.userId)) throw new ApiException(404,"订单不存在");
        return Result.success(order);
    }

    @PutMapping("/cancel/{id}")
    public Result<Void> cancel(@PathVariable long id) {
        service.transition(id,4,access.user());
        return Result.success();
    }
}
