package com.sim.classroom_companion.service;

import com.sim.classroom_companion.entity.Assignment;
import com.sim.classroom_companion.repository.AssignmentRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;

    public AssignmentService(AssignmentRepository assignmentRepository) {
        this.assignmentRepository = assignmentRepository;
    }

    public void saveAssignment(
            String title,
            String deadline
    ) {

        Assignment assignment = new Assignment();

        assignment.setTitle(title);

        assignment.setDeadline(deadline);

        assignment.setStatus("PENDING");

        assignmentRepository.save(assignment);
    }
    public List<Assignment> getAllAssignments() {

        return assignmentRepository.findAllByOrderByIdAsc();

    }
    public boolean completeAssignment(Long id) {

        Assignment assignment =
                assignmentRepository.findById(id)
                        .orElse(null);

        if (assignment == null) {
            return false;
        }

        assignment.setStatus("COMPLETED");

        assignmentRepository.save(assignment);

        return true;
    }
    public boolean addFeedback(Long id, String feedback) {

        Assignment assignment =
                assignmentRepository.findById(id)
                        .orElse(null);

        if (assignment == null) {
            return false;
        }

        assignment.setFeedback(feedback);

        assignmentRepository.save(assignment);

        return true;
    }
    public boolean markPending(Long id) {

        Assignment assignment =
                assignmentRepository.findById(id)
                        .orElse(null);

        if (assignment == null) {
            return false;
        }

        assignment.setStatus("PENDING");

        assignmentRepository.save(assignment);

        return true;
    }
    public boolean updateStatus(
            Long id,
            String status
    ) {

        Assignment assignment =
                assignmentRepository.findById(id)
                        .orElse(null);

        if (assignment == null) {
            return false;
        }

        assignment.setStatus(status);

        assignmentRepository.save(assignment);

        return true;
    }

}
