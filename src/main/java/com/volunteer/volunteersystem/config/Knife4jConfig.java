package com.volunteer.volunteersystem.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Knife4j/Swagger 接口文档配置
 */
@Configuration
public class Knife4jConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("爱心互助社区志愿者管理系统 API")
                        .description("志愿者管理系统后端接口文档，包含用户管理、活动管理、报名签到、服务记录、积分兑换等模块")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("刘姗姗")
                                .email("dev@volunteer.com")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("本地开发环境")
                ));
    }
}
