package main.aitesttool.repositories;

import main.aitesttool.models.UserStory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserStoryRepo extends JpaRepository<UserStory, Long> {
}
