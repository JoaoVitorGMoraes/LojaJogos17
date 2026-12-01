package br.com.lojajogos.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI lojaJogosOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Loja de Jogos API")
                        .description("API didática para cadastro de jogos, categorias, "
                                + "desenvolvedoras e movimentações de estoque.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Curso de Spring Boot 2026")));
    }
}
