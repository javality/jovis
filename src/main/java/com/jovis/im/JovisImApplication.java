package com.jovis.im;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.jovis.im.mapper")
public class JovisImApplication {

    public static void main(String[] args) {
        SpringApplication.run(JovisImApplication.class, args);
    }
}
