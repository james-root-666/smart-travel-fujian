package com.example.smarttrave.controller;

import com.example.smarttrave.entity.Review;
import com.example.smarttrave.service.AuthService;
import com.example.smarttrave.service.ReviewService;
import com.example.smarttrave.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;
    private final AuthService authService;
    private final JwtUtil jwtUtil;

    @PostMapping
    public ResponseEntity<?> addReview(@RequestHeader("Authorization") String authHeader, @RequestBody Review review) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
            }
            String token = authHeader.substring(7);
            String username = jwtUtil.getUsernameFromToken(token);
            var user = authService.getUserByUsername(username);

            if (user == null) {
                return ResponseEntity.status(404).body(Map.of("error", "User not found"));
            }

            review.setUserId(user.getId());
            Review savedReview = reviewService.addReview(review);
            return ResponseEntity.ok(savedReview);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/attraction/{attractionId}")
    public ResponseEntity<?> getReviews(@PathVariable Long attractionId) {
        List<Review> reviews = reviewService.getReviewsByAttractionId(attractionId);
        Double averageRating = reviewService.getAverageRating(attractionId);

        Map<String, Object> response = new HashMap<>();
        response.put("reviews", reviews);
        response.put("averageRating", averageRating);

        return ResponseEntity.ok(response);
    }
}
