package com.brandable.backend.controller;

import com.brandable.backend.common.ApiResponse;
import com.brandable.backend.dto.CreatePostRequest;
import com.brandable.backend.dto.CreateReservationRequest;
import com.brandable.backend.dto.CreateReplyRequest;
import com.brandable.backend.dto.CreateReviewRequest;
import com.brandable.backend.security.UserContext;
import com.brandable.backend.service.PlatformQueryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PublicController {
    private final PlatformQueryService queryService;

    @GetMapping("/home/overview")
    public ApiResponse<Map<String, Object>> homeOverview() {
        return ApiResponse.ok(queryService.homeOverview());
    }

    @GetMapping("/merchants")
    public ApiResponse<List<Map<String, Object>>> merchants() {
        return ApiResponse.ok(queryService.merchants());
    }

    @GetMapping("/forum/posts")
    public ApiResponse<List<Map<String, Object>>> forumPosts() {
        return ApiResponse.ok(queryService.forumPosts());
    }

    @GetMapping("/forum/sections")
    public ApiResponse<List<Map<String, Object>>> forumSections() {
        return ApiResponse.ok(queryService.forumSections());
    }

    @GetMapping("/forum/posts/page")
    public ApiResponse<Map<String, Object>> forumPostsPage(
            @RequestParam(required = false) Long sectionId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        var user = UserContext.currentUserOrNull();
        Long userId = user == null ? null : user.getId();
        return ApiResponse.ok(queryService.forumPostsPaged(userId, sectionId, keyword, page, pageSize));
    }

    @GetMapping("/forum/posts/{id}")
    public ApiResponse<Map<String, Object>> forumPostDetail(@PathVariable Long id) {
        return ApiResponse.ok(queryService.forumPostDetail(id));
    }

    @GetMapping("/forum/posts/{id}/replies")
    public ApiResponse<List<Map<String, Object>>> forumReplies(@PathVariable Long id) {
        return ApiResponse.ok(queryService.forumReplies(id));
    }

    @PostMapping("/forum/posts")
    public ApiResponse<String> createPost(@Valid @RequestBody CreatePostRequest request) {
        queryService.createForumPost(UserContext.currentUser(), request.getSectionId(), request.getTitle(), request.getContent());
        return ApiResponse.ok("created");
    }

    @PostMapping("/forum/posts/{id}/replies")
    public ApiResponse<String> createReply(@PathVariable Long id, @Valid @RequestBody CreateReplyRequest request) {
        queryService.createForumReply(UserContext.currentUser(), id, request.getContent());
        return ApiResponse.ok("created");
    }

    @PostMapping("/forum/posts/{id}/like")
    public ApiResponse<Map<String, Object>> toggleLike(@PathVariable Long id) {
        boolean liked = queryService.toggleForumLike(UserContext.currentUser(), id);
        return ApiResponse.ok(Map.of("liked", liked));
    }

    @PostMapping("/forum/posts/{id}/favorite")
    public ApiResponse<Map<String, Object>> toggleFavorite(@PathVariable Long id) {
        boolean favorited = queryService.toggleForumFavorite(UserContext.currentUser(), id);
        return ApiResponse.ok(Map.of("favorited", favorited));
    }

    @GetMapping("/forum/my/posts")
    public ApiResponse<List<Map<String, Object>>> myForumPosts() {
        return ApiResponse.ok(queryService.myForumPosts(UserContext.currentUser()));
    }

    @GetMapping("/forum/my/replies")
    public ApiResponse<List<Map<String, Object>>> myForumReplies() {
        return ApiResponse.ok(queryService.myForumReplies(UserContext.currentUser()));
    }

    @GetMapping("/forum/my/notifications")
    public ApiResponse<List<Map<String, Object>>> myForumNotifications() {
        var user = UserContext.currentUser();
        var list = queryService.myForumNotifications(user);
        queryService.markForumNotificationsRead(user);
        return ApiResponse.ok(list);
    }

    @PostMapping("/reservations")
    public ApiResponse<String> createReservation(@Valid @RequestBody CreateReservationRequest request) {
        queryService.createReservation(UserContext.currentUser(), request.getMerchantId(), request.getReserveTime(), request.getPeopleCount(), request.getRemark());
        return ApiResponse.ok("created");
    }

    @GetMapping("/reservations/my")
    public ApiResponse<List<Map<String, Object>>> myReservations() {
        var user = UserContext.currentUser();
        var list = queryService.myReservations(user);
        queryService.markReservationNotificationsRead(user);
        return ApiResponse.ok(list);
    }

    @PostMapping("/reviews")
    public ApiResponse<String> createReview(@Valid @RequestBody CreateReviewRequest request) {
        queryService.createReview(UserContext.currentUser(), request.getMerchantId(), request.getRating(), request.getContent());
        return ApiResponse.ok("created");
    }

    @GetMapping("/merchants/{id}/reviews")
    public ApiResponse<List<Map<String, Object>>> merchantReviews(@PathVariable Long id) {
        return ApiResponse.ok(queryService.merchantReviews(id));
    }

    @PostMapping("/merchant-favorites/{merchantId}/toggle")
    public ApiResponse<Map<String, Object>> toggleMerchantFavorite(@PathVariable Long merchantId) {
        boolean favorited = queryService.toggleMerchantFavorite(UserContext.currentUser(), merchantId);
        return ApiResponse.ok(Map.of("favorited", favorited));
    }

    @GetMapping("/merchant-favorites/my")
    public ApiResponse<List<Map<String, Object>>> myFavoriteMerchants() {
        return ApiResponse.ok(queryService.myFavoriteMerchants(UserContext.currentUser()));
    }
}
