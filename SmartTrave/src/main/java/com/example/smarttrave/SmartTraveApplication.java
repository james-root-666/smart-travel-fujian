package com.example.smarttrave;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.smarttrave.mapper")
public class SmartTraveApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(SmartTraveApplication.class, args);
    }
}
