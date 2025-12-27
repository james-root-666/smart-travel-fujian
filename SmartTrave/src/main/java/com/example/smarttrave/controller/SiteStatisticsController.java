package com.example.smarttrave.controller;

import com.example.smarttrave.service.SiteStatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SiteStatisticsController {

    private final SiteStatisticsService statisticsService;

    /**
     * 获取所有统计数据
     */
    @GetMapping
    public ResponseEntity<Map<String, Long>> getStatistics() {
        return ResponseEntity.ok(statisticsService.getAllStatistics());
    }
}
