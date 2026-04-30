package com.brandable.backend.controller;

import com.brandable.backend.common.ApiResponse;
import com.brandable.backend.dto.AdminCourseUpsertRequest;
import com.brandable.backend.dto.AdminForumModerateRequest;
import com.brandable.backend.dto.AdminMerchantUpsertRequest;
import com.brandable.backend.dto.AdminUserUpsertRequest;
import com.brandable.backend.service.PlatformQueryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final PlatformQueryService queryService;

    @GetMapping("/users")
    public ApiResponse<List<Map<String, Object>>> users() {
        return ApiResponse.ok(queryService.adminUsers());
    }

    @PostMapping("/users")
    public ApiResponse<String> createUser(@Valid @RequestBody AdminUserUpsertRequest request) {
        queryService.createAdminUser(request.getUsername(), request.getFullName(), request.getRoleCode(), request.getDepartment(), request.getMerchantId(), request.getStatus());
        return ApiResponse.ok("created");
    }

    @PutMapping("/users/{id}")
    public ApiResponse<String> updateUser(@PathVariable Long id, @Valid @RequestBody AdminUserUpsertRequest request) {
        queryService.updateAdminUser(id, request.getFullName(), request.getRoleCode(), request.getDepartment(), request.getMerchantId(), request.getStatus());
        return ApiResponse.ok("updated");
    }

    @GetMapping("/courses")
    public ApiResponse<List<Map<String, Object>>> courses() {
        return ApiResponse.ok(queryService.adminCourses());
    }

    @PostMapping("/courses")
    public ApiResponse<String> createCourse(@Valid @RequestBody AdminCourseUpsertRequest request) {
        queryService.createAdminCourse(request.getCourseNo(), request.getCourseName(), request.getCredit(), request.getTeacherId(), request.getTerm(), request.getStatus());
        return ApiResponse.ok("created");
    }

    @PutMapping("/courses/{id}")
    public ApiResponse<String> updateCourse(@PathVariable Long id, @Valid @RequestBody AdminCourseUpsertRequest request) {
        queryService.updateAdminCourse(id, request.getCourseNo(), request.getCourseName(), request.getCredit(), request.getTeacherId(), request.getTerm(), request.getStatus());
        return ApiResponse.ok("updated");
    }

    @GetMapping("/schedules")
    public ApiResponse<List<Map<String, Object>>> schedules() {
        return ApiResponse.ok(queryService.adminSchedules());
    }
    @PutMapping("/schedules/{id}")
    public ApiResponse<String> updateSchedule(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        queryService.updateAdminSchedule(
                id,
                Long.valueOf(String.valueOf(request.get("classroomId"))),
                Integer.valueOf(String.valueOf(request.get("weekday"))),
                String.valueOf(request.get("lessonSlot")),
                String.valueOf(request.get("weekRange")),
                String.valueOf(request.get("term"))
        );
        return ApiResponse.ok("updated");
    }

    @GetMapping("/merchants")
    public ApiResponse<List<Map<String, Object>>> merchants() {
        return ApiResponse.ok(queryService.adminMerchants());
    }

    @PostMapping("/merchants")
    public ApiResponse<String> createMerchant(@Valid @RequestBody AdminMerchantUpsertRequest request) {
        queryService.createAdminMerchant(request.getName(), request.getTypeId(), request.getPhone(), request.getAddress(), request.getBusinessHours(), request.getStatus(), request.getSortNo() == null ? 0 : request.getSortNo());
        return ApiResponse.ok("created");
    }

    @PutMapping("/merchants/{id}")
    public ApiResponse<String> updateMerchant(@PathVariable Long id, @Valid @RequestBody AdminMerchantUpsertRequest request) {
        queryService.updateAdminMerchant(id, request.getName(), request.getTypeId(), request.getPhone(), request.getAddress(), request.getBusinessHours(), request.getStatus(), request.getSortNo() == null ? 0 : request.getSortNo());
        return ApiResponse.ok("updated");
    }

    @GetMapping("/forum/posts")
    public ApiResponse<List<Map<String, Object>>> forumPosts() {
        return ApiResponse.ok(queryService.adminForumPosts());
    }

    @PutMapping("/forum/posts/{id}")
    public ApiResponse<String> moderateForum(@PathVariable Long id, @Valid @RequestBody AdminForumModerateRequest request) {
        queryService.updateForumPostStatus(id, request.getStatus());
        return ApiResponse.ok("updated");
    }

    @GetMapping("/register-requests")
    public ApiResponse<List<Map<String, Object>>> registerRequests() {
        return ApiResponse.ok(queryService.pendingAdminRegistrations());
    }

    @PutMapping("/register-requests/{id}/approve")
    public ApiResponse<String> approveRegister(@PathVariable Long id) {
        queryService.approveAdminRegistration(id);
        return ApiResponse.ok("approved");
    }

    @PutMapping("/register-requests/{id}/reject")
    public ApiResponse<String> rejectRegister(@PathVariable Long id) {
        queryService.rejectAdminRegistration(id);
        return ApiResponse.ok("rejected");
    }
}
