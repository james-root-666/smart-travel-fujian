package com.example.smarttrave.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.smarttrave.entity.SiteStatistics;
import com.example.smarttrave.mapper.SiteStatisticsMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SiteStatisticsService {

    private final SiteStatisticsMapper statisticsMapper;

    /**
     * 获取所有统计数据
     */
    public Map<String, Long> getAllStatistics() {
        List<SiteStatistics> statsList = statisticsMapper.selectList(null);
        Map<String, Long> result = new HashMap<>();
        for (SiteStatistics stat : statsList) {
            result.put(stat.getStatKey(), stat.getStatValue());
        }
        return result;
    }

    /**
     * 增加行程规划计数
     */
    public void incrementTripPlans() {
        statisticsMapper.incrementStat("trip_plans");
    }

    /**
     * 增加AI咨询计数
     */
    public void incrementAiConsultations() {
        statisticsMapper.incrementStat("ai_consultations");
    }

    /**
     * 获取单个统计值
     */
    public Long getStatValue(String statKey) {
        SiteStatistics stat = statisticsMapper.selectOne(
                Wrappers.lambdaQuery(SiteStatistics.class)
                        .eq(SiteStatistics::getStatKey, statKey));
        return stat != null ? stat.getStatValue() : 0L;
    }
}
