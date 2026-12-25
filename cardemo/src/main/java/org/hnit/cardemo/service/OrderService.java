package org.hnit.cardemo.service;

import org.hnit.cardemo.entity.Order;
import java.util.List;

public interface OrderService {
    Order createOrder(Order order);
    List<Order> getAllOrders();
    List<Order> getOrdersByUserId(Long userId);
    Order getOrderById(Long id);
    int cancelOrder(Long id);
    int deleteOrder(Long id);
}
