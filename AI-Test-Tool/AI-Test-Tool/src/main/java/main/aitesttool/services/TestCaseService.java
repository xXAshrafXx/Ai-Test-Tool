package main.aitesttool.services;

import jakarta.persistence.Column;
import main.aitesttool.models.Test;
import main.aitesttool.models.TestCase;
import main.aitesttool.repositories.TestCaseRepo;
import main.aitesttool.repositories.TestRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TestCaseService {

    @Autowired
    private TestCaseRepo testCaserepo;


    public TestCase updateTestCase(Long id, TestCase updatedTestCase) {
        TestCase testCase = testCaserepo.findById(id).orElseThrow();
        testCase.setDescription(updatedTestCase.getDescription());
        testCase.setSteps(updatedTestCase.getSteps());
        testCase.setPreConditions(updatedTestCase.getPreConditions());
        testCase.setPostConditions(updatedTestCase.getPostConditions());
        testCase.setExpectedResult(updatedTestCase.getExpectedResult());
        testCaserepo.save(testCase);
        return testCase;
    }

    public void saveTestCase(TestCase testCase) {
        testCaserepo.save(testCase);
    }
}