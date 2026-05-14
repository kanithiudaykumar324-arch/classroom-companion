package com.sim.classroom_companion.repository;

import com.sim.classroom_companion.entity.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    Optional<Assignment> findTopByOrderByIdDesc();
    List<Assignment> findAllByOrderByIdAsc();
}