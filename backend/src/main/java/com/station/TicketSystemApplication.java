package com.station;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 车站售票系统后端启动类
 */
@SpringBootApplication
@MapperScan("com.station.mapper")
public class TicketSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(TicketSystemApplication.class, args);
        System.out.println("=================================");
        System.out.println("车站售票系统启动成功！");
        System.out.println("接口地址：http://localhost:8080/api");
        System.out.println("=================================");
    }
}
