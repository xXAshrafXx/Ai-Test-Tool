package main.aitesttool.services;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@AllArgsConstructor
@Service
@Getter
@Setter
@NoArgsConstructor(force = true)
public class OllamaLocalService {

    private static final Logger logger = LoggerFactory.getLogger(OllamaLocalService.class);

    @Value("${spring.ai.ollama.local.api-key}")
    private String apiKey;

    @Value("${spring.ai.ollama.local.base-url}")
    private String baseUrl;

    @Value("${spring.ai.ollama.local.chat.options.model}")
    private String model;

    @Value("${spring.ai.ollama.local.chat.options.max-tokens}")
    private int maxTokens;

    @Value("${spring.ai.ollama.local.chat.options.temperature}")
    private double temperature;

    private final RestTemplate restTemplate;

    public OllamaLocalService(RestTemplate restTemplate, String ollamaApiKey, String ollamaBaseUrl, String ollamaModel) {
        this.restTemplate = restTemplate;
    }

    public OllamaLocalService(RestTemplate restTemplate, String ollamaApiKey, String ollamaBaseUrl, String ollamaModel, RestTemplate restTemplate1) {
        this.restTemplate = restTemplate1;
    }

    public String sendRequest(String prompt) {
        String url = baseUrl + "/v1/chat/completions"; // Ensure this is the correct endpoint

        // Create the request payload
        JSONObject payload = new JSONObject();
        payload.put("model", model);
        payload.put("messages", new JSONArray()
                .put(new JSONObject().put("role", "user").put("content", prompt))
        );
        payload.put("max_tokens", maxTokens);
        payload.put("temperature", temperature);

        // Set up HTTP headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + apiKey);

        // Create the HTTP entity with the headers and payload
        HttpEntity<String> requestEntity = new HttpEntity<>(payload.toString(), headers);

        logger.info("Sending request to Ollama Local API: {}", payload.toString());

        try {
            // Send the POST request and receive the response
            ResponseEntity<String> responseEntity = restTemplate.exchange(url, HttpMethod.POST, requestEntity, String.class);

            logger.info("Received response from Ollama Local API: {}", responseEntity.getBody());

            // Process the response
            if (responseEntity.getStatusCode() == HttpStatus.OK) {
                return responseEntity.getBody();
            } else {
                String errorMessage = "Failed to get a response from Ollama Local API: "
                        + responseEntity.getStatusCode() + " - " + responseEntity.getBody();
                logger.error(errorMessage);
                throw new RuntimeException(errorMessage);
            }
        } catch (Exception e) {
            logger.error("Error occurred while communicating with Ollama Local API: ", e);
            throw new RuntimeException("Error occurred while communicating with Ollama Local API: " + e.getMessage(), e);
        }
    }
}