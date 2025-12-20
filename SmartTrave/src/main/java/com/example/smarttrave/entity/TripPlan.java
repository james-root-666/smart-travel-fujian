package com.example.smarttrave.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("trip_plans")
public class TripPlan {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String destination;
    private LocalDate startDate;
    private Integer days;
    private String preferences;
    private String planDetails;
    private LocalDateTime createdAt;
}

