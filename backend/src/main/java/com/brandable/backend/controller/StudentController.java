package com.brandable.backend.controller;

import com.brandable.backend.common.ApiResponse;
import com.brandable.backend.security.UserContext;
import com.brandable.backend.service.PlatformQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentController {
    private final PlatformQueryService queryService;

    @GetMapping("/grades")
    public ApiResponse<List<Map<String, Object>>> grades(@RequestParam(required = false) String term) {
        return ApiResponse.ok(queryService.studentGrades(UserContext.currentUser().getId(), term));
    }

    @GetMapping("/exams")
    public ApiResponse<List<Map<String, Object>>> exams(@RequestParam(required = false) String term) {
        return ApiResponse.ok(queryService.studentExams(UserContext.currentUser().getId(), term));
    }

    @GetMapping("/schedules")
    public ApiResponse<List<Map<String, Object>>> schedules() {
        return ApiResponse.ok(queryService.studentSchedules(UserContext.currentUser().getId()));
    }
    @GetMapping("/courses/available")
    public ApiResponse<List<Map<String, Object>>> availableCourses(@RequestParam(required = false) String keyword) {
        return ApiResponse.ok(queryService.availableCoursesForStudent(UserContext.currentUser().getId(), keyword));
    }
    @PostMapping("/courses/join")
    public ApiResponse<String> joinCourse(@RequestBody Map<String, Object> request) {
        Long courseId = request.get("courseId") == null ? null : Long.valueOf(String.valueOf(request.get("courseId")));
        String term = String.valueOf(request.get("term"));
        if (courseId == null || term == null || term.isBlank()) return ApiResponse.fail("courseId/term required");
        queryService.studentJoinCourse(UserContext.currentUser().getId(), courseId, term);
        return ApiResponse.ok("joined");
    }

    @GetMapping("/classrooms/empty")
    public ApiResponse<List<Map<String, Object>>> emptyClassrooms(
            @RequestParam(defaultValue = "1") Integer weekday,
            @RequestParam(defaultValue = "1-2") String lessonSlot) {
        return ApiResponse.ok(queryService.emptyClassrooms(weekday, lessonSlot));
    }
}
