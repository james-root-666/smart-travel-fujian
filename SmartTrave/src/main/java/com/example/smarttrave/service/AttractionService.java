package com.example.smarttrave.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.smarttrave.entity.Attraction;
import com.example.smarttrave.mapper.AttractionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AttractionService {
    
    private final AttractionMapper attractionMapper;
    
    public List<Attraction> getAttractions(String keyword) {
        LambdaQueryWrapper<Attraction> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like(Attraction::getName, keyword)
                    .or()
                    .like(Attraction::getDescription, keyword)
                    .or()
                    .like(Attraction::getLocation, keyword));
        }
        return attractionMapper.selectList(wrapper);
    }
    
    public Attraction getAttractionById(Long id) {
        return attractionMapper.selectById(id);
    }
}

