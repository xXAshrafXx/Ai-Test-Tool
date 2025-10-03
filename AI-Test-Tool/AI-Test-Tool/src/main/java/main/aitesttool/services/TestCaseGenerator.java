package main.aitesttool.services;

import main.aitesttool.models.Test;
import main.aitesttool.models.TestCase;
import main.aitesttool.models.UserStory;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TestCaseGenerator {

    private static final Logger logger = LoggerFactory.getLogger(TestCaseGenerator.class);

    private final TestService testService;
    private final GroqService groqService;
    private OllamaLocalService ollamaService;
    private final TestCaseService testCaseService;

    @Value("${ai.provider}")
    private String aiProvider; // Configuration property for selecting AI provider

    public TestCaseGenerator(TestService testService, GroqService groqService, TestCaseService testCaseService) {
        this.testService = testService;
        this.groqService = groqService;
      //  this.ollamaService = ollamaService;
        this.testCaseService = testCaseService;
    }



    public static boolean isValidJson(String json) {
        try {
            new JSONObject(json);
            return true;
        } catch (JSONException e) {
            return false;
        }
    }

    private void parseAndStoreTestCases(String aiResponse, UserStory userStory) {
        logger.info("at parseAndStoreTestCases: {}", aiResponse);

        // Extract content from AI response
        JSONObject jsonObject = new JSONObject(aiResponse);
        String content = jsonObject.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content");

        logger.info("1 content: " + content);

        if (isValidJson(content)) {
            logger.info("jsonObjectArray is valid");
        } else {
            logger.info("jsonObjectArray is not valid");
        }

        JSONArray jsonObjectContent = new JSONArray(content);
        try {
            logger.info("at testCasesArray:");

            for (int i = 0; i < jsonObjectContent.length(); i++) {
                JSONObject testCaseJson = jsonObjectContent.getJSONObject(i);
                logger.info("testcase : " + i + testCaseJson);
                TestCase testCase = new TestCase();
                testCase.setDescription(testCaseJson.optString("description", ""));
                testCase.setExpectedResult(testCaseJson.optString("expected result", ""));
                testCase.setPostConditions(testCaseJson.optString("post conditions", ""));
                testCase.setPreConditions(testCaseJson.optString("pre conditions", ""));
                testCase.setSteps(testCaseJson.optString("steps", ""));
                testCase.setUserStory(userStory);
                testCaseService.saveTestCase(testCase);
            }

        } catch (Exception e) {
            logger.info("Exception is happened", e.getMessage());
            throw new RuntimeException(e);
        }
    }
    public void generateTestCasesForTest(Long testId) {
        Test test = testService.getTestById(testId)
                .orElseThrow(() -> new IllegalArgumentException("Test not found with ID: " + testId));

        List<UserStory> userStories = test.getUserStories();

        for (UserStory userStory : userStories) {
            String prompt = "You are a helpful assistant capable of generating software test cases. Make test cases for the following: "
                    + userStory.getDescription()
                    + "\nFormat the output as a JSON list of test cases, and each test case should include description, expected result, post conditions, pre conditions, and steps.ex: [ { \"description\": \"xxxx\", \"expected result\": \"xxxx\", \"post conditions\": \"xxxx\", \"pre conditions\": \"xxxx\", \"steps\":\"string that contains numbered steps separated by new line\"},{ \"description\": \"xxxx\", \"expected result\": \"xxxx\", \"post conditions\": \"xxxx\", \"pre conditions\": \"xxxx\", \"steps\": \"string that contains numbered steps separated by new line\" }] write only the JSON list";

            String response;
            if ("groq".equalsIgnoreCase(aiProvider)) {
                logger.info("Using Groq for generating test cases");
                response = groqService.sendRequest(prompt);
            } else if ("ollama".equalsIgnoreCase(aiProvider)) {
                logger.info("Using Ollama for generating test cases");
                response = ollamaService.sendRequest(prompt);
            } else {
                throw new IllegalArgumentException("Invalid AI provider specified: " + aiProvider);
            }

            logger.info("Received response from AI provider: {}", response);
            parseAndStoreTestCases(response, userStory);
        }
    }

}
