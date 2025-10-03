package main.aitesttool.config;

import org.springframework.web.client.RestTemplate;

public class OllamaClient {

    private final String baseUrl;
    private final RestTemplate restTemplate;

    public OllamaClient(String baseUrl, RestTemplate restTemplate) {
        this.baseUrl = baseUrl;
        this.restTemplate = restTemplate;
    }

    // Define methods to interact with the Ollama API
    public String sendRequest(String endpoint, Object request) {
        String url = baseUrl + endpoint;
        return restTemplate.postForObject(url, request, String.class);
    }
}
