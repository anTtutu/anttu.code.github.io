package com.anttu.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SpringDoc OpenAPI 全局配置
 *
 * Swagger UI 访问地址：http://localhost:8080/swagger-ui.html
 * OpenAPI JSON：http://localhost:8080/v3/api-docs
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("anttu.code.github.io API")
                        .description("工具箱项目接口文档，包含数据字典导出、应用认证、OTP登录、用户管理等模块")
                        .version("1.0.0")
                        .contact(new Contact().name("Anttu")));
    }
}
