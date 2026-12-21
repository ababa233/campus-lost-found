package com.campus.lostfound.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI 文档配置：访问 /swagger-ui.html 即可看到全部接口说明。
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI campusLostFoundOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("校园失物招领平台 API")
                        .description("课程期中项目 · 失物招领信息的增删改查、智能配对、认领验证与热力统计接口")
                        .version("v1.2")
                        .contact(new Contact().name("Campus Lost & Found").email("lostfound@example.edu"))
                        .license(new License().name("Apache-2.0").url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}
