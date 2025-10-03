package main.aitesttool.models;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Data
@Entity
public class Test {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 50)
    private String name;

    @OneToMany(mappedBy = "test")
    private List<UserStory> userStories;

    @OneToMany(mappedBy = "test")
    private List<Feature> features;

    public String getDescription() {

        return "";
    }
    }
