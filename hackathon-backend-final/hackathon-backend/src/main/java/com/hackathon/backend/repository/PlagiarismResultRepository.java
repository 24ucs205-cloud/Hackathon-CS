package com.hackathon.backend.repository;

import com.hackathon.backend.model.PlagiarismResult;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PlagiarismResultRepository extends MongoRepository<PlagiarismResult, String> {
}
