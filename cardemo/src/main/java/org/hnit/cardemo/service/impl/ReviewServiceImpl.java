package org.hnit.cardemo.service.impl;

import org.hnit.cardemo.entity.Review;
import org.hnit.cardemo.mapper.ReviewMapper;
import org.hnit.cardemo.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.List;

@Service
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private ReviewMapper reviewMapper;

    @Override
    public int addReview(Review review) {
        review.setCreateTime(new Date());
        return reviewMapper.insert(review);
    }

    @Override
    public List<Review> getAllReviews() {
        return reviewMapper.selectAll();
    }

    @Override
    public List<Review> getReviewsByUserId(Long userId) {
        return reviewMapper.selectByUserId(userId);
    }

    @Override
    public Review getReviewByOrderId(Long orderId) {
        return reviewMapper.selectByOrderId(orderId);
    }

    @Override
    public int deleteReview(Long id) {
        return reviewMapper.deleteById(id);
    }
}
