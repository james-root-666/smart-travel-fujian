package com.example.smarttrave.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationDTO {
    private List<RecommendationItem> hot;
    private RecommendationItem today;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RecommendationItem {
        private String title;
        private String description;
        private String image;
        private String icon;
        private List<String> tags;
        private Integer visitors;
        private Double rating;
    }
}
