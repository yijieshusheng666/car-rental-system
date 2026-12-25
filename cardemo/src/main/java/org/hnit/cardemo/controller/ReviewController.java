package org.hnit.cardemo.controller;

import java.util.List;

import org.hnit.cardemo.common.Result;
import org.hnit.cardemo.entity.Review;
import org.hnit.cardemo.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/review")
@CrossOrigin(origins = "*", allowCredentials = "false")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @PostMapping
    public Result<?> addReview(@RequestBody Review review) {
        reviewService.addReview(review);
        return Result.success("评价提交成功");
    }

    @GetMapping
    public Result<List<Review>> getAllReviews() {
        return Result.success(reviewService.getAllReviews());
    }

    @GetMapping("/user/{userId}")
    public Result<List<Review>> getByUserId(@PathVariable Long userId) {
        return Result.success(reviewService.getReviewsByUserId(userId));
    }

    @GetMapping("/order/{orderId}")
    public Result<Review> getByOrderId(@PathVariable Long orderId) {
        return Result.success(reviewService.getReviewByOrderId(orderId));
    }

    @DeleteMapping("/{id}")
    public Result<?> deleteReview(@PathVariable Long id) {
        reviewService.deleteReview(id);
        return Result.success("删除成功");
    }
}
