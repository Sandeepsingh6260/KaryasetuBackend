package co.karyasetu.controller;

import co.karyasetu.common.ApiResponse;
import co.karyasetu.dto.request.ReviewCreateRequest;
import co.karyasetu.dto.response.ReviewResponse;
import co.karyasetu.model.UserAccount;
import co.karyasetu.security.SecurityUtils;
import co.karyasetu.service.ReviewService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;
    private final SecurityUtils securityUtils;

    @PostMapping
    public ResponseEntity<ApiResponse<ReviewResponse>> createReview(
        @Valid @RequestBody ReviewCreateRequest request
    ) {
        UserAccount customer = securityUtils.getCurrentUser();
        ReviewResponse res = reviewService.createReview(customer, request);
        return ResponseEntity.ok(ApiResponse.ok("Aapka review submit ho gaya hai. Dhanyawaad!", res));
    }

    @GetMapping("/labour/{labourId}")
    public ResponseEntity<ApiResponse<List<ReviewResponse>>> getLabourReviews(
        @PathVariable("labourId") Long labourId
    ) {
        List<ReviewResponse> list = reviewService.getReviewsForLabour(labourId);
        return ResponseEntity.ok(ApiResponse.ok("Reviews load ho gaye", list));
    }
}
