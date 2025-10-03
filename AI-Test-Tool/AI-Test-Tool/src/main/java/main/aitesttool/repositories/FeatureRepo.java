package main.aitesttool.repositories;

import main.aitesttool.models.Feature;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeatureRepo extends JpaRepository<Feature, Long> {

}
