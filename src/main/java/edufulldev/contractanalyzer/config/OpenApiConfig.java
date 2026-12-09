package edufulldev.contractanalyzer.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI contractAnalyzerOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("AI Contract Analyzer API")
                        .version("1.0.0")
                        .description("""
                                REST API for contract management,
                                automated risk analysis using Generative AI,
                                and advanced SQL Server reporting.

                                Technologies:
                                Java 21, Spring Boot, Spring AI,
                                Ollama, SQL Server and JPA/Hibernate.

                                AI-generated analyses require human review
                                and do not replace professional legal assessment.
                                """)
                        .contact(new Contact()
                                .name("Eduardo César")
                                .url("https://github.com/edufulldev")))
                .servers(List.of(
                        new Server()
                                .url("/")
                                .description("Current environment")
                ));
    }
}