package capstone.dhop.site.configuration;

import capstone.dhop.site.constant.SecurityProperties;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class SwaggerConfiguration {

    private final SecurityProperties securityProperties;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(
                        new Info()
                                .title("DHop Site API")
                                .version("2.0")
                                .description("API documentation for DHop Site project"))
                .components(
                        new Components()
                                .addSecuritySchemes(
                                        "bearerAuth",
                                        new SecurityScheme()
                                                .type(SecurityScheme.Type.HTTP)
                                                .scheme("bearer")
                                                .bearerFormat("JWT")))
                .servers(
                        List.of(
                                new io.swagger.v3.oas.models.servers.Server()
                                        .url(securityProperties.getAllowedOrigins()[1])
                                        .description("Development API"),
                                new io.swagger.v3.oas.models.servers.Server()
                                        .url(securityProperties.getAllowedOrigins()[3])
                                        .description("Production API")))
                .security(List.of(new SecurityRequirement().addList("bearerAuth")));
    }

    @Bean
    public GroupedOpenApi groupedOpenAPI() {
        return GroupedOpenApi.builder().group("dhop.site").packagesToScan("capstone.dhop.site").build();
    }
}
