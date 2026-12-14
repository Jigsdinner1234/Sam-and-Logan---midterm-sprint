package com.example.sprintapi.repository;

import com.example.sprintapi.model.Gate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GateRepository extends JpaRepository<Gate, Long> {
}
