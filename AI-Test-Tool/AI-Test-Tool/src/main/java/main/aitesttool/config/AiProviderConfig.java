package main.aitesttool.config;

import main.aitesttool.services.OllamaLocalService;
import main.aitesttool.services.GroqService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class AiProviderConfig {

    @Value("${ai.provider}")
    private String aiProvider;

    @Bean
    public Object aiService(RestTemplate restTemplate,
                            @Value("${ollama.api-key}") String ollamaApiKey,
                            @Value("${ollama.base-url}") String ollamaBaseUrl,
                            @Value("${ollama.model}") String ollamaModel) {
        if ("ollama".equalsIgnoreCase(aiProvider)) {
            return new OllamaLocalService(restTemplate, ollamaApiKey, ollamaBaseUrl, ollamaModel);
        } else if ("groq".equalsIgnoreCase(aiProvider)) {
            return new GroqService(restTemplate); // Assuming GroqService is implemented
        } else {
            throw new IllegalArgumentException("Unknown AI provider: " + aiProvider);
        }
    }
}
