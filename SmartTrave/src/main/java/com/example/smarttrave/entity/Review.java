package com.example.smarttrave.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("reviews")
public class Review {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long attractionId;
    private Integer rating;
    private String comment;
    private LocalDateTime createdAt;

    // Transient field for user display (username)
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String username;

    // Transient field for user avatar (optional)
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private String userAvatar;
}
