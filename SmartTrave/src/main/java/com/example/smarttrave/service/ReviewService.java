package com.example.smarttrave.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.smarttrave.entity.Review;
import com.example.smarttrave.mapper.ReviewMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewMapper reviewMapper;

    public Review addReview(Review review) {
        review.setCreatedAt(LocalDateTime.now());
        reviewMapper.insert(review);
        return review;
    }

    public List<Review> getReviewsByAttractionId(Long attractionId) {
        return reviewMapper.selectByAttractionIdWithUser(attractionId);
    }

    public Double getAverageRating(Long attractionId) {
        QueryWrapper<Review> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("avg(rating) as avg_rating");
        queryWrapper.eq("attraction_id", attractionId);

        List<Map<String, Object>> result = reviewMapper.selectMaps(queryWrapper);
        if (result != null && !result.isEmpty() && result.get(0) != null) {
            Object avg = result.get(0).get("avg_rating");
            if (avg != null) {
                return Double.valueOf(avg.toString());
            }
        }
        return 0.0;
    }
}
