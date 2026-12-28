package org.hnit.cardemo.service;

import org.hnit.cardemo.common.*;
import org.hnit.cardemo.entity.*;
import org.hnit.cardemo.mapper.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import static org.hnit.cardemo.common.ApiException.*;

import java.time.LocalDateTime;

@Service
public class ReviewService {
    private final ReviewMapper reviews;
    private final OrderMapper orders;

    public ReviewService(ReviewMapper reviews, OrderMapper orders) {
        this.reviews = reviews;
        this.orders = orders;
    }

    @Transactional
    public void add(Review review, User user) {
        require(review.orderId != null && review.rating != null && review.rating>=1 && review.rating<=5
            && validText(review.content,500), "请填写 1–5 分评分和 500 字内的评价");
        Order order = orders.lock(review.orderId);
        require(order != null && user.id.equals(order.userId) && order.status == 3, "仅能评价本人已完成的订单");
        if (reviews.selectByOrderId(order.id) != null) throw new ApiException(409, "该订单已评价");
        review.createTime = LocalDateTime.now(RentalData.ZONE);
        reviews.insert(review);
    }
}
