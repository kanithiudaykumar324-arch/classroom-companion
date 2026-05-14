package com.sim.classroom_companion.controller;

import com.sim.classroom_companion.service.AssignmentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AssignmentController {

    private final AssignmentService assignmentService;

    public AssignmentController(
            AssignmentService assignmentService
    ) {
        this.assignmentService = assignmentService;
    }

    @GetMapping("/assignments")
    public String viewAssignments(Model model) {

        model.addAttribute(
                "assignments",
                assignmentService.getAllAssignments()
        );

        return "assignments";
    }

    @GetMapping("/teacher")
    public String teacherDashboard(Model model) {

        model.addAttribute(
                "assignments",
                assignmentService.getAllAssignments()
        );

        return "teacher";
    }

    @GetMapping("/student")
    public String studentDashboard(Model model) {

        model.addAttribute(
                "assignments",
                assignmentService.getAllAssignments()
        );

        return "student";
    }
}