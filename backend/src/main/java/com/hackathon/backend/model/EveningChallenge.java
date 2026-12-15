package com.hackathon.backend.model;

import com.hackathon.backend.model.enums.Difficulty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Document(collection = "evening_challenges")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EveningChallenge {

    @Id
    private String id;

    private String title;

    private String description;

    private String referenceImage;

    private Difficulty difficulty; // EASY, MEDIUM, HARD

    private List<String> requiredTechnologies = new ArrayList<>();
}
