package com.jota.pix_flow.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI(){
        return  new OpenAPI()
                .info(new Info()
                        .title("PixFlow API")
                        .version("1,0")
                        .description("""
                                API de transferências financeiras assíncronas
                                utilizando Spring Boot, Kafka e PostgreSQL.
                                
                                Projeto desenvolvido para estudo de:
                                - Arquitetura orientada a eventos
                                - Kafka Producer/Consumer
                                - Processamento assíncrono
                                - Sistemas financeiros distribuídos
                                """)
                );
    }
}
