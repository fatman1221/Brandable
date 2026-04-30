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
@RequestMapping("/api/merchant")
@RequiredArgsConstructor
public class MerchantController {
    private final PlatformQueryService queryService;

    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Object>> dashboard() {
        var user = UserContext.currentUser();
        if (user.getMerchantId() == null) {
            return ApiResponse.fail("No merchant bound to current account");
        }
        return ApiResponse.ok(Map.of(
                "merchantId", user.getMerchantId(),
                "reviews", queryService.merchantReviews(user.getMerchantId()),
                "reservations", queryService.merchantReservations(user.getMerchantId())
        ));
    }
}
