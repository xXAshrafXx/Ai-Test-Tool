
package main.aitesttool.controllers;

import jakarta.persistence.EntityNotFoundException;
import main.aitesttool.models.Test;
import main.aitesttool.models.TestCase;
import main.aitesttool.services.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/tests")
public class TestController {

    private final ExcelImportService excelImportService;
    private final TestService testService;
    private final TestCaseService testCaseService;
    private final WordExportService wordExportService;
    private final GroqService groqService;
    private final TestCaseGenerator testCaseGenerator;
    private final OllamaLocalService ollamaLocalService; // New service added
    private static final Logger logger = LoggerFactory.getLogger(TestController.class);

    public TestController(ExcelImportService excelImportService, TestService testService, TestCaseService testCaseService,
                          WordExportService wordExportService, GroqService groqService, TestCaseGenerator testCaseGenerator,
                          OllamaLocalService ollamaLocalService) {
        this.excelImportService = excelImportService;
        this.testService = testService;
        this.testCaseService = testCaseService;
        this.wordExportService = wordExportService;
        this.groqService = groqService;
        this.testCaseGenerator = testCaseGenerator;
        this.ollamaLocalService = ollamaLocalService; // Initialize new service
    }

    @PostMapping(value = "/import", consumes = {"multipart/form-data"})
    public ResponseEntity<?> importTest(@RequestParam("file") MultipartFile file, @RequestParam("testName") String testName) {
        try {
            Test test = excelImportService.importTest(file, testName);
            return ResponseEntity.ok(test);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error importing test: " + e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unexpected error: " + e.getMessage());
        }
    }

    @GetMapping(value = "/gen-test-cases/{testId}")
    public ResponseEntity<?> genTestById(@PathVariable("testId") Long testId) {
        try {
            testCaseGenerator.generateTestCasesForTest(testId);
            return ResponseEntity.ok("Test cases generated successfully.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error generating test cases: " + e.getMessage());
        }
    }

    @GetMapping(value = "/get/{testId}")
    public ResponseEntity<Test> getTestById(@PathVariable("testId") Long testId) {
        return testService.getTestById(testId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping(value = "/getAll")
    public List<Test> getTests() {
        return testService.getAllTests();
    }

    @GetMapping("/export/{testId}")
    public ResponseEntity<byte[]> exportTestToWord(@PathVariable Long testId) {
        try {
            byte[] wordDocument = wordExportService.exportTestToWord(testId);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "test_" + testId + ".docx");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(wordDocument);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<TestCase> updateTestCase(@PathVariable Long id, @RequestBody TestCase updatedTestCase) {
        logger.info("@updateTestCase :id " + id);
        try {
            TestCase testCase = testCaseService.updateTestCase(id, updatedTestCase);
            return ResponseEntity.ok(testCase);
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // New endpoint to interact with OllamaLocalService
    @PostMapping("/ollama/local")
    public ResponseEntity<?> sendPromptToOllamaLocal(@RequestBody String prompt) {
        try {
            String response = ollamaLocalService.sendRequest(prompt);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error communicating with Ollama Local API: " + e.getMessage());
        }
    }

    // Inner class for import response
    private record ImportResponse(Test test, String groqResponse) {

    }
    @Autowired
    CurlService curlService;
    @GetMapping("/trigger-curl")
    public String triggerCurl() {

        return curlService.callCurl();
    }
}
