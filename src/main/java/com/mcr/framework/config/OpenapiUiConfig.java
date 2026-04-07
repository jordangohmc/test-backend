package com.mcr.framework.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenapiUiConfig {
    @Bean
    public GroupedOpenApi webUserApi() {
        return GroupedOpenApi.builder()
                .group("Web-User")
                .pathsToMatch("/user/**")
                .build();
    }

    @Bean
    public GroupedOpenApi employeeApi() {
        return GroupedOpenApi.builder()
                .group("Web-Employee")
                .pathsToMatch("/employee/**", "/user/login-by-param")
                .build();
    }

    @Bean
    public GroupedOpenApi humanResourceApi() {
        return GroupedOpenApi.builder()
                .group("Web-Human-Resource 23-09-03")
                .pathsToMatch("/hr/**", "/user/login-by-param")
                .build();
    }

    @Bean
    public GroupedOpenApi administratorApi() {
        return GroupedOpenApi.builder()
                .group("Web-Administrator")
                .pathsToMatch("/administrator/**", "/user/login-by-param")
                .build();
    }

    @Bean
    public GroupedOpenApi taskApi() {
        return GroupedOpenApi.builder()
                .group("Web-Task")
                .pathsToMatch("/task-management/**", "/user/login-by-param")
                .build();
    }

    @Bean
    public GroupedOpenApi fieldInspectionApi() {
        return GroupedOpenApi.builder()
                .group("Web-Field-Inspection")
                .pathsToMatch("/field-inspection/**")
                .build();
    }

    @Bean
    public GroupedOpenApi inventoryApi() {
        return GroupedOpenApi.builder()
                .group("Web-Inventory")
                .pathsToMatch("/inventory/**", "/user/login-by-param")
                .build();
    }

    @Bean
    public GroupedOpenApi treeIdentity() {
        return GroupedOpenApi.builder()
                .group("PT-Tree-Management")
                .pathsToMatch("/plantation/tree/**", "/user/login-by-param")
                .build();
    }

    @Bean
    public GroupedOpenApi commonApi() {
        return GroupedOpenApi.builder()
                .group("Common-Unit")
                .pathsToMatch("/common/**", "/user/login-by-param")
                .build();
    }

    @Bean
    public GroupedOpenApi testApi() {
        return GroupedOpenApi.builder()
                .group("Testing-Unit")
                .pathsToMatch("/test/**")
                .build();
    }

    @Bean
    public GroupedOpenApi allApi() {
        return GroupedOpenApi.builder()
                .group("All API")
                .pathsToMatch("/**")
                .build();
    }

    @Bean
    public GroupedOpenApi mobileTask() {
        return GroupedOpenApi.builder()
                .group("Mobile-Task 23-08-29")
                .pathsToMatch("/apps/task/**", "/user/login-by-param")
                .build();
    }

    @Bean
    public GroupedOpenApi mobileFieldInspection() {
        return GroupedOpenApi.builder()
                .group("Mobile-Field Inspection")
                .pathsToMatch("/apps/field-inspection/**", "/user/login-by-param")
                .build();
    }

    @Bean
    public OpenAPI docsOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Top-Fruits Backend API")
                        .description("SpringBoot3 API Document")
                        .version("v0.7")
                        .license(new License().name("Apache 2.0").url("https://springdoc.org")))
                .externalDocs(new ExternalDocumentation()
                        .description("Top-Fruits Documentation")
                        .url("http://localhost:8026/swagger-ui/index.html"))
                .components(new Components()
                        .addSecuritySchemes("SERVER_TOKEN",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.APIKEY)
                                        .in(SecurityScheme.In.HEADER)
                                        .name("SERVER_TOKEN")
                        )
                ).addSecurityItem(new SecurityRequirement().addList("SERVER_TOKEN"));
    }

}
