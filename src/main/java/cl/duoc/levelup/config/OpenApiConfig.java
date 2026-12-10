package cl.duoc.levelup.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Documentación Swagger disponible en /swagger-ui.html (botón "Authorize" para pegar el JWT). */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI levelUpOpenApi() {
        return new OpenAPI()
                .info(new Info().title("LEVEL/UP API").version("1.0.0")
                        .description("API REST de la tienda de videojuegos LEVEL/UP (DSY1104 Desarrollo Fullstack II). "
                                + "Para probar endpoints protegidos: POST /api/auth/login, copia el accessToken y pégalo en Authorize."))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")));
    }
}
