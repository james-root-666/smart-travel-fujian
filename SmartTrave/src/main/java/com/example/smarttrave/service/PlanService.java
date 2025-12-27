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
    private final SiteStatisticsService statisticsService;

    public TripPlan planTrip(Long userId, String destination, LocalDate startDate,
            Integer days, String preferencesJson, String preferencesForAI, List<Integer> priceRange) {
        try {
            String budgetInfo = (priceRange != null && priceRange.size() == 2)
                    ? String.format("，预算区间为%d-%d元", priceRange.get(0), priceRange.get(1))
                    : "";

            String prompt = String.format(
                    "请为我在%s规划一个%d天的旅行行程%s，出发日期是%s。我的偏好是：%s。请提供详细的行程安排。请以JSON格式返回，严格包含以下必须字段：\n" +
                            "1. summary（行程摘要）\n" +
                            "2. attractions（景点列表，包含name, location, description, latitude, longitude）\n" +
                            "3. itinerary（详细每日行程数组），每个元素包含：date, day, plan（数组，包含 time, activity）\n" +
                            "4. totalDistance（总距离）\n" +
                            "5. notes（注意事项）\n" +
                            "不需要markdown代码块格式，直接返回JSON字符串。",
                    destination, days, budgetInfo, startDate, preferencesForAI);

            // 使用独立的 MemoryId (userId + "_PLANNING")，避免污染通用聊天的上下文
            // 这样“聊天助手”不会因为看到了这里的 JSON 历史而开始总是回复 JSON
            String aiResponse = chatService.chat(userId + "_PLANNING", prompt);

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

            // 增加行程规划统计计数
            statisticsService.incrementTripPlans();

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
