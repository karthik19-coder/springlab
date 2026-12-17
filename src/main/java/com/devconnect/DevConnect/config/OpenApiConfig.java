package com.devconnect.DevConnect.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI 3 / Swagger UI configuration defining API metadata and module tag groups.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI devConnectOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("DevConnect REST API")
                        .version("v1")
                        .description("RESTful API for managing Developers, Skills, and Projects in DevConnect.")
                        .contact(new Contact()
                                .name("DevConnect Backend Team")))
                .tags(List.of(
                        new Tag()
                                .name("Developer API")
                                .description("Endpoints for creating, retrieving, searching, and updating Developer profiles"),
                        new Tag()
                                .name("Project API")
                                .description("Endpoints for creating, retrieving, searching, and updating Projects and Developer-Project associations")
                ));
    }
}

