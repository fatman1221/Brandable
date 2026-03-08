package com.brandable.backend.controller;

import com.brandable.backend.common.ApiResponse;
import com.brandable.backend.service.PlatformQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/meta")
@RequiredArgsConstructor
public class MetaController {
    private final PlatformQueryService queryService;

    @GetMapping("/terms")
    public ApiResponse<List<String>> terms() {
        return ApiResponse.ok(queryService.terms());
    }
}
