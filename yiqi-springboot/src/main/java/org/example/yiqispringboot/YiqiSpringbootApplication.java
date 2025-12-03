package org.example.yiqispringboot;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("org.example.yiqispringboot.mapper")
public class YiqiSpringbootApplication {

    public static void main(String[] args) {
        SpringApplication.run(YiqiSpringbootApplication.class, args);
    }

}
