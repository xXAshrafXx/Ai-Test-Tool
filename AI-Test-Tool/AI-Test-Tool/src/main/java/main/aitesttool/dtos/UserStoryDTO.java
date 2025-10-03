package main.aitesttool.dtos;

import lombok.Data;
import jakarta.persistence.*;

@Data
public class UserStoryDTO {

    @Column(length = 2000)
    private String description;

    @Column(length = 2000)
    private String acceptanceCriteria;

    @Column(length = 30)
    private String priority;
}