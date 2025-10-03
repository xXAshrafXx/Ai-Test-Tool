package main.aitesttool.repositories;

import main.aitesttool.models.TestCase;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TestCaseRepo extends JpaRepository<TestCase, Long> {
}
