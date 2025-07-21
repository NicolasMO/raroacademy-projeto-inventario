package br.com.raroacademy.projetofinal.config.swagger;

import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.customizers.GlobalOpenApiCustomizer;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

@Configuration
public class SwaggerConfig {

    private static final Set<String> TIPOS_OCULTAR = Set.of(
            "Pageable",
            "SortObject",
            "PageableObject",
            "Page"
    );

    @Bean
    public OpenApiCustomizer removeTiposSpringDoSchema() {
        return openApi -> {
            Components components = openApi.getComponents();
            if (components != null && components.getSchemas() != null) {
                components.getSchemas().keySet().removeIf(schema ->
                        TIPOS_OCULTAR.stream().anyMatch(schema::contains)
                );
            }
        };
    }

    @Bean
    public OpenAPI configuraAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Raro Inventário")
                        .description("Swagger da Raro Inventário com Spring Boot e REST")
                        .version("1.0.0"));
    }

    @Bean
    public GlobalOpenApiCustomizer sortSchemasAlphabetically() {
        return openApi -> {
            Map<String, Schema> schemas = openApi.getComponents().getSchemas();
            openApi.getComponents().setSchemas(new TreeMap<>(schemas));
        };
    }
}
