package com.example.smarttrave.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.smarttrave.entity.TripPlan;
import com.example.smarttrave.mapper.TripPlanMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PlanService {

    private final TripPlanMapper tripPlanMapper;
    private final ChatService chatService;
    private final ObjectMapper objectMapper;

    public TripPlan planTrip(Long userId, String destination, LocalDate startDate,
            Integer days, String preferencesJson, String preferencesForAI, List<Integer> priceRange) {
        try {
            String budgetInfo = (priceRange != null && priceRange.size() == 2)
                    ? String.format("，预算区间为%d-%d元", priceRange.get(0), priceRange.get(1))
                    : "";

            String prompt = String.format(
                    "请为我在%s规划一个%d天的旅行行程%s，出发日期是%s。我的偏好是：%s。请提供详细的行程安排，包括每天要游览的景点、推荐的路线和注意事项。请以JSON格式返回，包含summary（行程摘要）、attractions（景点列表，每个景点包含name、location、description，以及该地点的精确坐标latitude和longitude）、totalDistance（总距离，单位km）等字段。",
                    destination, days, budgetInfo, startDate, preferencesForAI);

            String aiResponse = chatService.chat(userId, prompt);

            // 提取JSON内容（去除markdown代码块）
            String jsonContent = aiResponse;
            if (jsonContent.contains("```json")) {
                jsonContent = jsonContent.substring(jsonContent.indexOf("```json") + 7);
            }
            if (jsonContent.contains("```")) {
                jsonContent = jsonContent.substring(0, jsonContent.indexOf("```"));
            }
            jsonContent = jsonContent.trim();

            TripPlan plan = new TripPlan();
            plan.setUserId(userId);
            plan.setDestination(destination);
            plan.setStartDate(startDate);
            plan.setDays(days);
            plan.setPreferences(preferencesJson);
            plan.setPlanDetails(jsonContent);
            plan.setCreatedAt(java.time.LocalDateTime.now());

            tripPlanMapper.insert(plan);
            return plan;
        } catch (Exception e) {
            throw new RuntimeException("行程规划失败：" + e.getMessage(), e);
        }
    }

    public List<TripPlan> getUserPlans(Long userId) {
        LambdaQueryWrapper<TripPlan> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TripPlan::getUserId, userId)
                .orderByDesc(TripPlan::getCreatedAt);
        return tripPlanMapper.selectList(queryWrapper);
    }
}
