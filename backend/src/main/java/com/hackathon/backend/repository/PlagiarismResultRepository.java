package com.hackathon.backend.repository;

import com.hackathon.backend.model.PlagiarismResult;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlagiarismResultRepository extends JpaRepository<PlagiarismResult, String> {
}
