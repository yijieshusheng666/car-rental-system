package org.hnit.cardemo.service;

import org.hnit.cardemo.common.*;
import org.hnit.cardemo.entity.*;
import org.hnit.cardemo.mapper.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import static org.hnit.cardemo.common.ApiException.*;

import java.math.*;
import java.time.*;
import org.springframework.transaction.annotation.Isolation;

@Service
public class OrderService {
    private final CarMapper cars;
    private final OrderMapper orders;

    public OrderService(CarMapper cars, OrderMapper orders) {
        this.cars = cars;
        this.orders = orders;
    }

    public static BigDecimal price(BigDecimal rate, long days, int plan) {
        int insurance = switch (plan) {
            case 0 -> 0;
            case 1 -> 30;
            case 2 -> 50;
            default -> throw new ApiException(400, "请选择保险方案");
        };
        BigDecimal rent = rate.multiply(BigDecimal.valueOf(days));
        if (days >= 7) rent = rent.subtract(rent.movePointLeft(1).setScale(2, RoundingMode.HALF_UP));
        return rent.add(BigDecimal.valueOf(insurance * days + 20));
    }

    static long days(LocalDateTime start, LocalDateTime end) {
        require(start != null && end != null && end.isAfter(start), "还车时间须晚于取车时间");
        require(start.getSecond()==0 && end.getSecond()==0 && start.getNano()==0 && end.getNano()==0,
                "租期精确到分钟");
        long days = (Duration.between(start,end).toMinutes()+1439)/1440;
        require(days <= 90, "单次租期不能超过 90 天");
        return days;
    }

    // All bookings for a vehicle serialize on the same row. Read committed sees the preceding winner.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public Order create(Order order, long uid) {
        require(order.carId != null && order.storeId != null && order.plan != null, "请完整选择车辆、门店和保险");
        long days = days(order.startTime, order.endTime);
        require(order.startTime.isAfter(LocalDateTime.now(RentalData.ZONE)), "取车时间须晚于当前时间");
        require(validText(order.contactName,30) && order.contactPhone != null &&
                order.contactPhone.matches("1[3-9][0-9]{9}"), "联系人信息有误");
        require(order.remark == null || order.remark.length() <= 250, "备注过长");
        require(order.payment != null && List.of("微信支付","支付宝","银行卡").contains(order.payment), "请选择支付方式");
        Car car = cars.lock(order.carId);
        require(car != null && car.status == 0, "该车辆当前无法预订");
        require(order.startTime.getYear() <= 9999 && order.endTime.getYear() <= 9999, "租期超出范围");
        Store store = cars.store(order.storeId);
        require(store != null && store.openAt(order.startTime.toLocalTime()) && store.openAt(order.endTime.toLocalTime()),
                "请在门店营业时间内取还车");
        if (orders.conflicts(car.id, order.startTime, order.endTime) > 0) {
            throw new ApiException(409, "该时段已被预订，请更换时间或车辆");
        }
        BigDecimal total = price(car.dailyPrice, days, order.plan);
        if (order.totalAmount != null && total.compareTo(order.totalAmount) != 0) {
            throw new ApiException(409, "价格已变化，请刷新后重新确认");
        }
        order.id = null;
        order.dailyPrice = car.dailyPrice;
        order.totalAmount = total;
        order.userId = uid;
        order.status = 1;
        order.createTime = LocalDateTime.now(RentalData.ZONE);
        orders.insert(order);
        return orders.selectById(order.id);
    }

    @Transactional
    public void transition(long id, int next, User actor) {
        Order order = orders.lock(id);
        if (order == null) throw new ApiException(404, "订单不存在");
        if (!actor.admin && (order.userId.longValue() != actor.id.longValue() || next != 4)) {
            throw new ApiException(403, "无权变更该订单");
        }
        require((order.status == 1 && (next == 2 || next == 4)) || (order.status == 2 && next == 3),
                "订单状态已变化，无法执行此操作");
        if (next != 4) {
            Car car = cars.lock(order.carId);
            if (next == 2) {
                require(car.status == 0, "车辆当前无法交付");
                LocalDateTime now = LocalDateTime.now(RentalData.ZONE);
                require(!now.isBefore(order.startTime) && now.isBefore(order.endTime), "请在预约租期内办理取车");
            }
            cars.setStatus(car.id, next == 2 ? 1 : 0);
        }
        orders.updateStatus(id,next);
    }
}
