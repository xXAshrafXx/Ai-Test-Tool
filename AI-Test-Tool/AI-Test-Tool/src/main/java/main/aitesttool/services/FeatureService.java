package main.aitesttool.services;

import main.aitesttool.models.Feature;
import main.aitesttool.repositories.FeatureRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FeatureService {

    @Autowired
    private FeatureRepo featureRepo;

    /**
     * Saves a new or existing Feature entity.
     *
     * @param feature The Feature entity to save.
     * @return The saved Feature entity.
     */
    public Feature saveFeature(Feature feature) {
        return featureRepo.save(feature);
    }

    /**
     * Retrieves a Feature entity by its ID.
     *
     * @param id The ID of the Feature entity to retrieve.
     * @return An Optional containing the Feature entity if found, otherwise empty.
     */
    public Optional<Feature> getFeatureById(Long id) {
        return featureRepo.findById(id);
    }

    /**
     * Updates an existing Feature entity.
     *
     * @param id The ID of the Feature entity to update.
     * @param updatedFeature The updated Feature entity.
     * @return The updated Feature entity.
     */
    public Feature updateFeature(Long id, Feature updatedFeature) {
        Feature feature = featureRepo.findById(id).orElseThrow(() -> new RuntimeException("Feature not found with ID: " + id));
        feature.setDescription(updatedFeature.getDescription());
        return featureRepo.save(feature);
    }

    /**
     * Deletes a Feature entity by its ID.
     *
     * @param id The ID of the Feature entity to delete.
     */
    public void deleteFeature(Long id) {
        featureRepo.deleteById(id);
    }

    public List<Feature> getFeaturesByTestId(Long testId) {


        return List.of();
    }
    }

