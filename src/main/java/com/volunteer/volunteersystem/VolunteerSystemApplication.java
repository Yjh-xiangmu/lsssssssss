package com.volunteer.volunteersystem;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan("com.volunteer.volunteersystem.mapper")
@EnableScheduling
public class VolunteerSystemApplication {
	public static void main(String[] args) {
		SpringApplication.run(VolunteerSystemApplication.class, args);
		System.out.println("===================================");
		System.out.println("志愿者管理系统启动成功！");
		System.out.println("前端访问地址: http://localhost:8080/login.html");
		System.out.println("API 文档地址: http://localhost:8080/doc.html");
		System.out.println("Swagger UI: http://localhost:8080/swagger-ui.html");
		System.out.println("===================================");
	}
}