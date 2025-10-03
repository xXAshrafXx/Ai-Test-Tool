package main.aitesttool.services;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class GroqService {

    private static final Logger logger = LoggerFactory.getLogger(GroqService.class);

    @Value("${spring.ai.openai.api-key}")
    private String apiKey;

    @Value("${spring.ai.openai.base-url}")
    private String baseUrl;

    @Value("${spring.ai.openai.chat.options.model}")
    private String model;

    @Value("${spring.ai.openai.chat.options.max-tokens}")
    private int maxTokens;

    @Value("${spring.ai.openai.chat.options.temperature}")
    private double temperature;

    private final RestTemplate restTemplate;

    public GroqService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String sendRequest(String prompt) {
        String url = baseUrl;

        // Create the request payload
        JSONObject payload = new JSONObject();
        payload.put("model", model); // Include model
        payload.put("messages", new JSONObject[] {
                new JSONObject().put("role", "user").put("content", prompt) // Use 'content' for the prompt
        });
        payload.put("max_tokens", maxTokens); // Max tokens
        payload.put("temperature", temperature); // Temperature

        // Set up HTTP headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + apiKey); // API key

        // Create the HTTP entity with the headers and payload
        HttpEntity<String> requestEntity = new HttpEntity<>(payload.toString(), headers);

        logger.info("Sending request to Groq API: {}", payload.toString());

        try {
            // Send the POST request and receive the response
            ResponseEntity<String> responseEntity = restTemplate.exchange(url, HttpMethod.POST, requestEntity, String.class);

            logger.info("Received response from Groq API: {}", responseEntity.getBody());

            // Process the response
            if (responseEntity.getStatusCode() == HttpStatus.OK) {
                return responseEntity.getBody();
            } else {
                throw new RuntimeException("Failed to get a response from Groq API: " + responseEntity.getStatusCode() + " - " + responseEntity.getBody());
            }
        } catch (Exception e) {
            logger.error("Error occurred while communicating with Groq API: ", e);
            throw new RuntimeException("Error occurred while communicating with Groq API: " + e.getMessage(), e);
        }
    }
}
