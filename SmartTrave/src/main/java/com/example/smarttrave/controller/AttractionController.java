package com.example.smarttrave.controller;

import com.example.smarttrave.entity.Attraction;
import com.example.smarttrave.service.AttractionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attractions")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AttractionController {
    
    private final AttractionService attractionService;
    
    @GetMapping
    public ResponseEntity<List<Attraction>> getAttractions(
            @RequestParam(required = false) String keyword) {
        List<Attraction> attractions = attractionService.getAttractions(keyword);
        return ResponseEntity.ok(attractions);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Attraction> getAttraction(@PathVariable Long id) {
        Attraction attraction = attractionService.getAttractionById(id);
        if (attraction == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(attraction);
    }
}

