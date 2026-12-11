package com.example.demo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Swagger sayfasında (/swagger-ui.html) görünen başlık ve açıklama
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI giderTakipOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Gider Takip API")
                .version("1.0")
                .description("Harcamaları ekleme, listeleme, güncelleme ve silme işlemleri. "
                        + "Her endpoint'i \"Try it out\" ile buradan deneyebilirsiniz. "
                        + "Web arayüzü ana sayfada: /"));
    }
}
