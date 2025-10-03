package main.aitesttool.dtos;

import lombok.Data;
import jakarta.persistence.*;

@Data
public class FeatureDTO {

    @Column(length = 2000)
    private String description;
}