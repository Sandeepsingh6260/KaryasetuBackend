package co.karyasetu.service;

import co.karyasetu.dto.request.ReviewCreateRequest;
import co.karyasetu.dto.response.ReviewResponse;
import co.karyasetu.model.UserAccount;
import java.util.List;

public interface ReviewService {
    ReviewResponse createReview(UserAccount customer, ReviewCreateRequest request);
    List<ReviewResponse> getReviewsForLabour(Long labourId);
}
