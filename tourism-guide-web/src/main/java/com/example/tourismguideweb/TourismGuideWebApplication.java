package com.example.tourismguideweb;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.tourismguideweb.mapper")
public class TourismGuideWebApplication {

    public static void main(String[] args) {
        SpringApplication.run(TourismGuideWebApplication.class, args);
    }

}