package org.hnit.cardemo.service;

import java.util.List;
import org.hnit.cardemo.entity.Review;

public interface ReviewService {
    int addReview(Review review);
    List<Review> getAllReviews();
    List<Review> getReviewsByUserId(Long userId);
    Review getReviewByOrderId(Long orderId);
    int deleteReview(Long id);
}
