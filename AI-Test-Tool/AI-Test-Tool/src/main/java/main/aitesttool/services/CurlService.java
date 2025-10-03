package main.aitesttool.services;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class CurlService {

    private final RestTemplate restTemplate;

    public CurlService() {
        this.restTemplate = new RestTemplate();
    }

    public String callCurl() {
        String url = "http://localhost:11434/api/generate";

        // Create headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Create JSON body
        Map<String, Object> jsonBody = new HashMap<>();
        jsonBody.put("model", "qwen2:0.5b");
        jsonBody.put("prompt", "[INST] why is the sky blue? [/INST]");
        jsonBody.put("raw", true);
        jsonBody.put("stream", false);

        // Wrap the request body
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(jsonBody, headers);

        // Send the POST request
        ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);

        return response.getBody();
    }
}

