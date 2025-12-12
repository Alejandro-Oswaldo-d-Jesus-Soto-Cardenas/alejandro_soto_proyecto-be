package pe.edu.vallegrande.vinumaw.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;

@Configuration
public class OpenApiConfig implements WebMvcConfigurer {

    @Bean
    public GroupedOpenApi publicApi() {
        return GroupedOpenApi.builder()
                .group("vinumaw-api")
                .pathsToMatch("/**")  // MUESTRA TODO: /api/**, /v1/api/**, etc.
                .build();
    }

    @Bean
    public OpenAPI apiInfo(@Value("${server.url:}") String serverUrl) {
        OpenAPI openAPI = new OpenAPI()
                .info(new Info()
                        .title("VINUM AW - API Completa")
                        .description("CRUD de compras + maestro")
                        .version("1.0.0")
                        .license(new License().name("Valle Grande").url("https://vallegrande.edu.pe"))
                );

        if (!serverUrl.isEmpty()) {
            openAPI.addServersItem(new Server().url(serverUrl));
        }

        return openAPI;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*");
    }
}