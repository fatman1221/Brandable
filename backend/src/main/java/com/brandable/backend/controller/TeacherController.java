package com.brandable.backend.controller;

import com.brandable.backend.common.ApiResponse;
import com.brandable.backend.dto.TeacherGradeUpsertRequest;
import com.brandable.backend.security.UserContext;
import com.brandable.backend.service.PlatformQueryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/teacher")
@RequiredArgsConstructor
public class TeacherController {
    private final PlatformQueryService queryService;

    @GetMapping("/schedules")
    public ApiResponse<List<Map<String, Object>>> schedules(@RequestParam(required = false) String term) {
        return ApiResponse.ok(queryService.teacherSchedules(UserContext.currentUser().getId(), term));
    }

    @GetMapping("/courses")
    public ApiResponse<List<Map<String, Object>>> courses(@RequestParam(required = false) String term) {
        return ApiResponse.ok(queryService.teacherCourses(UserContext.currentUser().getId(), term));
    }

    @GetMapping("/grades")
    public ApiResponse<List<Map<String, Object>>> grades(@RequestParam Long courseId, @RequestParam(required = false) String term) {
        return ApiResponse.ok(queryService.teacherGrades(UserContext.currentUser().getId(), courseId, term));
    }

    @GetMapping("/course-students")
    public ApiResponse<List<Map<String, Object>>> courseStudents(@RequestParam Long courseId, @RequestParam(required = false) String term) {
        if (term == null || term.isBlank()) {
            return ApiResponse.ok(Collections.emptyList());
        }
        return ApiResponse.ok(queryService.teacherCourseStudents(UserContext.currentUser().getId(), courseId, term));
    }

    @PostMapping("/grades")
    public ApiResponse<String> upsert(@Valid @RequestBody TeacherGradeUpsertRequest request) {
        int rows = queryService.upsertGrade(
                UserContext.currentUser().getId(),
                request.getStudentId(),
                request.getCourseId(),
                request.getTerm(),
                request.getScore(),
                request.getGpa()
        );
        if (rows <= 0) {
            return ApiResponse.fail("No permission for this course");
        }
        return ApiResponse.ok("saved");
    }

    @GetMapping("/exams")
    public ApiResponse<List<Map<String, Object>>> exams(@RequestParam(required = false) String term) {
        return ApiResponse.ok(queryService.teacherExams(UserContext.currentUser().getId(), term));
    }

    @GetMapping("/classrooms/empty")
    public ApiResponse<List<Map<String, Object>>> emptyClassrooms(
            @RequestParam(defaultValue = "1") Integer weekday,
            @RequestParam(defaultValue = "1-2") String lessonSlot) {
        return ApiResponse.ok(queryService.emptyClassrooms(weekday, lessonSlot));
    }
}
