package co.karyasetu.mapper;

import co.karyasetu.dto.response.ReviewResponse;
import co.karyasetu.model.Review;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ReviewMapper {

    public List<String> parseTags(String tagsCsv) {
        if (tagsCsv == null || tagsCsv.isBlank()) {
            return List.of();
        }
        return Arrays.stream(tagsCsv.split(","))
            .map(String::trim)
            .filter(val -> !val.isEmpty())
            .toList();
    }

    public String joinTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return "";
        }
        return String.join(",", tags);
    }

    public ReviewResponse toResponse(Review review) {
        if (review == null) {
            return null;
        }
        return ReviewResponse.builder()
            .id(review.getId())
            .bookingId(review.getBooking() != null ? review.getBooking().getId() : null)
            .customerId(review.getCustomer() != null ? review.getCustomer().getId() : null)
            .customerName(review.getCustomer() != null ? review.getCustomer().getFullName() : "Customer")
            .labourId(review.getLabour() != null ? review.getLabour().getId() : null)
            .labourName(review.getLabour() != null ? review.getLabour().getFullName() : "Kaarigar")
            .rating(review.getRating())
            .comment(review.getComment())
            .tags(parseTags(review.getTagsCsv()))
            .createdAt(review.getCreatedAt())
            .build();
    }
}
