package main.aitesttool.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class OllamaConfig {

    @Bean
    public RestTemplate ollamaRestTemplate() {
        return new RestTemplate();
    }

    @Bean
    public OllamaClient ollamaClient(RestTemplate ollamaRestTemplate) {
        String baseUrl = "http://localhost:8080"; // Adjust if necessary
        return new OllamaClient(baseUrl, ollamaRestTemplate);
    }
}
