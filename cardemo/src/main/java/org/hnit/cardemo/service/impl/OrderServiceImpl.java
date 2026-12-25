package org.hnit.cardemo.service.impl;

import org.hnit.cardemo.entity.Order;
import org.hnit.cardemo.mapper.OrderMapper;
import org.hnit.cardemo.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Override
    public Order createOrder(Order order) {
        order.setCreateTime(new Date());
        if (order.getStatus() == null) {
            order.setStatus(1);
        }
        orderMapper.insert(order);
        return order;
    }

    @Override
    public List<Order> getAllOrders() {
        return orderMapper.selectAll();
    }

    @Override
    public List<Order> getOrdersByUserId(Long userId) {
        return orderMapper.selectByUserId(userId);
    }

    @Override
    public Order getOrderById(Long id) {
        return orderMapper.selectById(id);
    }

    @Override
    public int cancelOrder(Long id) {
        return orderMapper.updateStatus(id, 0);
    }

    @Override
    public int deleteOrder(Long id) {
        return orderMapper.deleteById(id);
    }
}
