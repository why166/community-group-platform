package com.community.group.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class Knife4jConfig {

    /**
     * 配置OpenAPI文档信息
     *
     * @return OpenAPI实例
     */
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("社区团购平台 API文档")
                        .description("社区团购平台微服务API接口文档")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Community Group")
                                .email("support@community-group.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}
