package org.hnit.cardemo.controller;

import org.hnit.cardemo.common.*;
import org.hnit.cardemo.entity.*;
import org.hnit.cardemo.mapper.*;
import org.hnit.cardemo.service.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import static org.hnit.cardemo.common.ApiException.*;

@RestController
@RequestMapping("/api/review")
public class ReviewController {
    private final Access access;
    private final ReviewMapper reviews;
    private final ReviewService service;

    public ReviewController(Access access, ReviewMapper reviews, ReviewService service) {
        this.access = access;
        this.reviews = reviews;
        this.service = service;
    }

    @PostMapping
    public Result<Void> add(@RequestBody Review review) {
        service.add(review,access.user());
        return Result.success();
    }

    @GetMapping
    public Result<List<Review>> all(@RequestParam(required=false) Long carId) {
        List<Review> list = reviews.selectAll(carId);
        list.forEach(review -> review.orderId = null);
        return Result.success(list);
    }

    @GetMapping("/user/{userId}")
    public Result<List<Review>> mine(@PathVariable long userId) {
        access.owner(userId);
        return Result.success(reviews.selectByUserId(userId));
    }

    @GetMapping("/order/{orderId}")
    public Result<Review> byOrder(@PathVariable long orderId) {
        User user = access.user();
        Review review = reviews.selectByOrderId(orderId);
        if (review != null && !user.id.equals(review.userId)) throw new ApiException(403, "无权查看此订单");
        return Result.success(review);
    }
}
