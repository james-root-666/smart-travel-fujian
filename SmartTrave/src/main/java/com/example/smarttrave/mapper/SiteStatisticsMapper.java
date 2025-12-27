package com.example.smarttrave.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.smarttrave.entity.SiteStatistics;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface SiteStatisticsMapper extends BaseMapper<SiteStatistics> {

    @Update("UPDATE site_statistics SET stat_value = stat_value + 1 WHERE stat_key = #{statKey}")
    int incrementStat(String statKey);
}
