package com.example.smarttrave.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("site_statistics")
public class SiteStatistics {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String statKey;
    private Long statValue;
    private String description;
    private LocalDateTime updatedAt;
}
