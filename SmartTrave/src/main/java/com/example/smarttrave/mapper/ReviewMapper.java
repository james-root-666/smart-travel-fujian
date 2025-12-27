package com.example.smarttrave.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.smarttrave.entity.Review;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import java.util.List;

@Mapper
public interface ReviewMapper extends BaseMapper<Review> {

    @Select("SELECT r.*, u.username FROM reviews r LEFT JOIN users u ON r.user_id = u.id WHERE r.attraction_id = #{attractionId} ORDER BY r.created_at DESC")
    List<Review> selectByAttractionIdWithUser(Long attractionId);
}
