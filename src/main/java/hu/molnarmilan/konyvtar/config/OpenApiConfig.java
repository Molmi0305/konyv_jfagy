package hu.molnarmilan.konyvtar.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

  @Bean
  OpenAPI libraryOpenApi() {
    return new OpenAPI()
        .info(
            new Info()
                .title("Könyvtár API")
                .version("v1")
                .description("Könyvek és olvasók kezelése, kölcsönzés és visszavétel."));
  }
}