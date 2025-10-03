package main.aitesttool.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class TestCase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 2000)
    private String description;

    @Column(length = 2000)
    private String steps;

    @Column(length = 2000)
    private String preConditions;

    @Column(length = 2000)
    private String postConditions;

    @Column(length = 2000)
    private String expectedResult;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "user_story_id", nullable = true)
    private UserStory userStory;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "feature_id", nullable = true)
    private Feature feature;

    public void setTest(Test test) {

    }
}