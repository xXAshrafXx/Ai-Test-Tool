package main.aitesttool.controllers;

import main.aitesttool.services.OllamaLocalService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ollama")
public class OllamaLocalController {

    @Autowired
    private final OllamaLocalService ollamaLocalService;
    private static final Logger logger = LoggerFactory.getLogger(OllamaLocalController.class);

    public OllamaLocalController(OllamaLocalService ollamaLocalService) {
        this.ollamaLocalService = ollamaLocalService;
    }

    @PostMapping("/send-prompt")
    public ResponseEntity<String> sendPrompt(@RequestParam String prompt) {
        logger.info("Received prompt: {}", prompt);
        try {
            String response = ollamaLocalService.sendRequest(prompt);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error occurred while sending prompt to Ollama Local: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error: " + e.getMessage());
        }
    }
}