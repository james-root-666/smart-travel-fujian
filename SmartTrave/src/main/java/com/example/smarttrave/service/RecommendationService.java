package com.example.smarttrave.service;

import com.example.smarttrave.dto.RecommendationDTO;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
public class RecommendationService {

    public RecommendationDTO getHomeRecommendations() {
        return RecommendationDTO.builder()
                .hot(Arrays.asList(
                        RecommendationDTO.RecommendationItem.builder()
                                .title("武夷山风景区")
                                .description("世界文化与自然双重遗产，以丹霞地貌和茶文化闻名")
                                .image("https://th.bing.com/th/id/OIP.r7F0IVX2I6EXNGrXwez2fQHaEo?w=317&h=180&c=7&r=0&o=7&dpr=1.5&pid=1.7&rm=3")
                                .icon("🏔️")
                                .tags(Arrays.asList("5A景区", "世界遗产", "自然风光"))
                                .build(),
                        RecommendationDTO.RecommendationItem.builder()
                                .title("鼓浪屿")
                                .description("海上花园，万国建筑博览，音乐之岛")
                                .image("https://youimg1.c-ctrip.com/target/0105u1200087cqv2aD4F0_D_10000_1200.jpg?proc=autoorient")
                                .icon("🏛️")
                                .tags(Arrays.asList("5A景区", "世界遗产", "历史文化"))
                                .build(),
                        RecommendationDTO.RecommendationItem.builder()
                                .title("厦门大学")
                                .description("中国最美大学，面朝大海，春暖花开")
                                .image("https://th.bing.com/th/id/R.e6009f1fa68e628fbea646a64c5b364f?rik=YOZdXbhBzF6vtA&riu=http%3a%2f%2fi4.qhimg.com%2ft0148cb44ba1fb18516.jpg&ehk=1LGpHp7%2b3ArFptKvZlHT6PS%2f1DNQJFuaQjn4PfI2yWM%3d&risl=&pid=ImgRaw&r=0")
                                .icon("🌊")
                                .tags(Arrays.asList("教育", "历史建筑", "网红打卡"))
                                .build()))
                .today(RecommendationDTO.RecommendationItem.builder()
                        .title("永定土楼")
                        .description("福建土楼是客家文化的象征，独特的圆形建筑风格令人叹为观止")
                        .image("https://th.bing.com/th/id/OIP.ALIWbvr1SsF3fYj652wr6QHaEK?w=292&h=180&c=7&r=0&o=7&dpr=1.5&pid=1.7&rm=3")
                        .icon("🏘️")
                        .visitors(8560)
                        .rating(4.8)
                        .build())
                .build();
    }
}
