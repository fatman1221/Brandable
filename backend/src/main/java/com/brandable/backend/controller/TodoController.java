package com.brandable.backend.controller;

import com.brandable.backend.common.ApiResponse;
import com.brandable.backend.security.UserContext;
import com.brandable.backend.service.PlatformQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/todo")
@RequiredArgsConstructor
public class TodoController {
    private final PlatformQueryService queryService;

    @GetMapping("/summary")
    public ApiResponse<Map<String, Object>> summary() {
        return ApiResponse.ok(queryService.todoSummary(UserContext.currentUser()));
    }
}
