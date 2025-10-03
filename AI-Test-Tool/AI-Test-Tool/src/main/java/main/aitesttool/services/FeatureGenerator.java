package main.aitesttool.services;

import main.aitesttool.models.Feature;
import main.aitesttool.models.Test;
import main.aitesttool.models.TestCase;
import main.aitesttool.models.UserStory;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class FeatureGenerator {

    private static final Logger logger = LoggerFactory.getLogger(FeatureGenerator.class);

    private final TestService testService;
    private final GroqService groqService;
    @Autowired
    // private final OllamaLocalService ollamaService;
    private final FeatureService featureService;
    private final TestCaseService testCaseService;
    private final OllamaLocalService ollamalocalService;

    @Value("${ai.provider}")
    private String aiProvider; // Configuration property for selecting AI provider
    private OllamaLocalService ollamaService;

    public FeatureGenerator(TestService testService, GroqService groqService, OllamaLocalService ollamaService, FeatureService featureService, TestCaseService testCaseService) {
        this.testService = testService;
        this.groqService = groqService;
        this.ollamalocalService = ollamaService;
        this.featureService = featureService;
        this.testCaseService = testCaseService;
    }

    public void generateFeaturesForTest(Long testId) {
        Test test = testService.getTestById(testId)
                .orElseThrow(() -> new IllegalArgumentException("Test not found with ID: " + testId));

        List<UserStory> userStories = test.getUserStories();

        for (UserStory userStory : userStories) {
            String prompt = "You are a helpful assistant capable of generating software features. Generate features for the following user story: "
                    + userStory.getDescription()
                    + "\nFormat the output as a JSON list of features, and each feature should include description. Example: [ { \"description\": \"xxxx\" }, { \"description\": \"xxxx\" } ] write only the JSON list";

            String response;
            if ("groq".equalsIgnoreCase(aiProvider)) {
                logger.info("Using Groq for generating features");
                response = groqService.sendRequest(prompt);
            } else if ("ollama".equalsIgnoreCase(aiProvider)) {
                logger.info("Using Ollama for generating features");
                response = ollamaService.sendRequest(prompt);
            } else {
                throw new IllegalArgumentException("Invalid AI provider specified: " + aiProvider);
            }

            logger.info("Received response from AI provider: {}", response);
            parseAndStoreFeatures(response, userStory);
        }
    }

    public static boolean isValidJson(String json) {
        try {
            new JSONObject(json);
            return true;
        } catch (JSONException e) {
            return false;
        }
    }

    private void parseAndStoreFeatures(String aiResponse, UserStory userStory) {
        logger.info("at parseAndStoreFeatures: {}", aiResponse);

        // Extract content from AI response
        String content;
        try {
            JSONObject jsonObject = new JSONObject(aiResponse);
            content = jsonObject.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content");
        } catch (JSONException e) {
            logger.error("Failed to parse AI response: {}", e.getMessage());
            throw new RuntimeException("Failed to parse AI response", e);
        }

        logger.info("Content from AI response: " + content);

        if (!isValidJson(content)) {
            logger.error("Invalid JSON format in AI response content");
            throw new RuntimeException("Invalid JSON format in AI response content");
        }

        JSONArray jsonObjectContent = new JSONArray(content);
        try {
            logger.info("Parsing features array:");

            for (int i = 0; i < jsonObjectContent.length(); i++) {
                JSONObject featureJson = jsonObjectContent.getJSONObject(i);
                logger.info("Feature {}: {}", i, featureJson);
                Feature feature = new Feature();
                feature.setDescription(featureJson.optString("description", ""));
                feature.setTest(userStory.getTest());
                featureService.saveFeature(feature);
            }

        } catch (Exception e) {
            logger.error("Exception occurred while parsing features: {}", e.getMessage());
            throw new RuntimeException("Exception occurred while parsing features", e);
        }
    }

    public void generateTestCasesFromFeatures(Long testId) {
        Test test = testService.getTestById(testId)
                .orElseThrow(() -> new IllegalArgumentException("Test not found with ID: " + testId));

        List<Feature> features = featureService.getFeaturesByTestId(testId);

        for (Feature feature : features) {
            // Generate test cases from each feature
            List<TestCase> testCases = generateTestCasesFromFeature(feature);

            // Save the generated test cases
            for (TestCase testCase : testCases) {
                testCase.setTest(test);
                testCaseService.saveTestCase(testCase);
            }
        }
    }

    public List<TestCase> generateTestCasesFromFeature(Feature feature) {
        // Example logic - Replace with actual implementation
        List<TestCase> testCases = new ArrayList<>();

        // Create a dummy test case for the feature
        TestCase testCase = new TestCase();
        testCase.setDescription("Test case for feature: " + feature.getDescription());
        testCase.setExpectedResult("Expected result for feature: " + feature.getDescription());
        testCase.setPreConditions("Pre-conditions for feature: " + feature.getDescription());
        testCase.setPostConditions("Post-conditions for feature: " + feature.getDescription());
        testCase.setSteps("Steps for feature: " + feature.getDescription());

        testCases.add(testCase);

        return testCases;
    }
}