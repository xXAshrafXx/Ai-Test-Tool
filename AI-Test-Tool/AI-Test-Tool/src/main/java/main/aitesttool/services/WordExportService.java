package main.aitesttool.services;

import jakarta.persistence.EntityNotFoundException;
import main.aitesttool.models.Feature;
import main.aitesttool.models.Test;
import main.aitesttool.models.TestCase;
import main.aitesttool.models.UserStory;
import main.aitesttool.repositories.TestRepo;
import org.apache.poi.xwpf.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class WordExportService {

    @Autowired
    private TestRepo testRepository;

    public byte[] exportTestToWord(Long testId) throws IOException {

        Optional<Test> optionalTest = testRepository.findById(testId);

        if (!optionalTest.isPresent()) {
            throw new EntityNotFoundException("Test with ID " + testId + " not found.");
        }

        Test test = optionalTest.get();

        XWPFDocument document = new XWPFDocument();

        // Add Title
        XWPFParagraph title = document.createParagraph();
        title.setAlignment(ParagraphAlignment.CENTER);
        XWPFRun titleRun = title.createRun();
        titleRun.setText(test.getName());
        titleRun.setBold(true);
        titleRun.setFontSize(20);

        // Add User Stories
        addUserStories(document, test.getUserStories());

        // Add Features
        addFeatures(document, test.getFeatures());

        // Write the document content to a byte array
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            document.write(out);
            return out.toByteArray();
        }
    }

    private void addUserStories(XWPFDocument document, List<UserStory> userStories) {
        if (userStories == null || userStories.isEmpty()) {
            return;
        }

        XWPFParagraph sectionTitle = document.createParagraph();
        XWPFRun sectionTitleRun = sectionTitle.createRun();
        sectionTitleRun.setText("User Stories");
        sectionTitleRun.setBold(true);
        sectionTitleRun.setFontSize(16);

        for (UserStory userStory : userStories) {
            XWPFParagraph userStoryPara = document.createParagraph();
            XWPFRun userStoryRun = userStoryPara.createRun();
            userStoryRun.setText("• " + userStory.getDescription());
            userStoryRun.setFontSize(14);
            userStoryRun.setBold(true);

            addAcceptanceCriteria(document, userStory.getAcceptanceCriteria());
            addTestCases(document, userStory.getTestCases());
        }
    }

    private void addTestCases(XWPFDocument document, List<TestCase> testCases) {
        if (testCases == null || testCases.isEmpty()) {
            return;
        }

        for (TestCase testCase : testCases) {
            document.createParagraph().setPageBreak(true); // Start a new page for each test case

            XWPFParagraph testCasePara = document.createParagraph();
            XWPFRun testCaseRun = testCasePara.createRun();
            testCaseRun.setText("Test Case: " + testCase.getDescription());
            testCaseRun.setFontSize(12);
            testCaseRun.setBold(true);

            addTestCaseDetails(document, testCase);
        }
    }

    private void addTestCaseDetails(XWPFDocument document, TestCase testCase) {
        addNumberedParagraphs(document, "Steps:", testCase.getSteps(), false);
        addNumberedParagraphs(document, "Pre-Conditions:", testCase.getPreConditions(), false);
        addNumberedParagraphs(document, "Post-Conditions:", testCase.getPostConditions(), false);
        addNumberedParagraphs(document, "Expected Result:", testCase.getExpectedResult(), true); // No numbering for Expected Result
    }


    private void addNumberedParagraphs(XWPFDocument document, String title, String content, boolean isExpectedResult) {
        XWPFParagraph titlePara = document.createParagraph();
        XWPFRun titleRun = titlePara.createRun();
        titleRun.setText(title);
        titleRun.setBold(true);

        String[] lines = content.split("\\n"); // Split by new lines

        for (int i = 0; i < lines.length; i++) {
            if (!lines[i].trim().isEmpty()) {
                XWPFParagraph linePara = document.createParagraph();
                XWPFRun lineRun = linePara.createRun();
                if (isExpectedResult) {
                    lineRun.setText(lines[i].trim()); // Do not number expected result
                } else {
                    lineRun.setText(lines[i].trim()); // Number other sections
                }
                lineRun.setFontSize(12);
            }
        }
    }



    private void addAcceptanceCriteria(XWPFDocument document, String acceptanceCriteria) {
        XWPFParagraph criteriaTitlePara = document.createParagraph();
        XWPFRun criteriaTitleRun = criteriaTitlePara.createRun();
        criteriaTitleRun.setText("Acceptance Criteria:");
        criteriaTitleRun.setItalic(true);
        criteriaTitleRun.setFontSize(12);

        String[] criteriaLines = acceptanceCriteria.split("\\d+\\."); // Split by numbers followed by a dot
        for (int i = 1; i < criteriaLines.length; i++) { // Start numbering from 1
            if (!criteriaLines[i].trim().isEmpty()) {
                XWPFParagraph criteriaLinePara = document.createParagraph();
                XWPFRun criteriaLineRun = criteriaLinePara.createRun();
                criteriaLineRun.setText(i + ". " + criteriaLines[i].trim());
                criteriaLineRun.setFontSize(12);
            }
        }
    }


    private void addFeatures(XWPFDocument document, List<Feature> features) {
        if (features == null || features.isEmpty()) {
            return;
        }

        XWPFParagraph sectionTitle = document.createParagraph();
        XWPFRun sectionTitleRun = sectionTitle.createRun();
        sectionTitleRun.setText("Features");
        sectionTitleRun.setBold(true);
        sectionTitleRun.setFontSize(16);

        for (Feature feature : features) {
            XWPFParagraph featurePara = document.createParagraph();
            XWPFRun featureRun = featurePara.createRun();
            featureRun.setText("• " + feature.getDescription());
            featureRun.setFontSize(14);
            featureRun.setBold(true);

            addTestCases(document, feature.getTestCases());
        }
    }
}
