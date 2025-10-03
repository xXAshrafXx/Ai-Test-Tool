package main.aitesttool.services;

import main.aitesttool.models.Test;
import main.aitesttool.models.TestCase;
import main.aitesttool.repositories.TestCaseRepo;
import main.aitesttool.repositories.TestRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.persistence.EntityNotFoundException;


import java.util.List;
import java.util.Optional;

@Service
public class TestService {

    @Autowired
    private TestRepo testRepo;

    @Autowired
    private TestCaseRepo testCaseRepo;

    public Optional<Test> getTestById(Long testId)
    {
        return testRepo.findById(testId);
    }

    public List<Test> getAllTests()
    {
        return testRepo.findAll();
    }

    public TestCase updateTestCase(Long id, TestCase updatedTestCase) {
return null;
    }

    public void saveTestCase(TestCase testCase) {

    }

    }
