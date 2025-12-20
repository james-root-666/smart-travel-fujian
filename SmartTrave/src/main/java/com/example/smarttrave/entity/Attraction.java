package com.example.smarttrave.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("attractions")
public class Attraction {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String location;
    private String description;
    private String image;
    private String details;
    private Double latitude;
    private Double longitude;
}

