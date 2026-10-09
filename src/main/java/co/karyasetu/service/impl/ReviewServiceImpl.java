package co.karyasetu.service.impl;

import co.karyasetu.dto.request.ReviewCreateRequest;
import co.karyasetu.dto.response.ReviewResponse;
import co.karyasetu.exception.BadRequestException;
import co.karyasetu.exception.NotFoundException;
import co.karyasetu.exception.UnauthorizedException;
import co.karyasetu.mapper.ReviewMapper;
import co.karyasetu.model.Booking;
import co.karyasetu.model.LabourProfile;
import co.karyasetu.model.Notification;
import co.karyasetu.model.Review;
import co.karyasetu.model.UserAccount;
import co.karyasetu.model.enums.BookingStatus;
import co.karyasetu.repository.BookingRepository;
import co.karyasetu.repository.LabourProfileRepository;
import co.karyasetu.repository.NotificationRepository;
import co.karyasetu.repository.ReviewRepository;
import co.karyasetu.service.ReviewService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;
    private final LabourProfileRepository labourProfileRepository;
    private final NotificationRepository notificationRepository;
    private final ReviewMapper reviewMapper;

    @Override
    @Transactional
    public ReviewResponse createReview(UserAccount customer, ReviewCreateRequest request) {
        if (customer == null) throw new UnauthorizedException("Login zaroori hai");

        Booking booking = bookingRepository.findById(request.getBookingId())
            .orElseThrow(() -> new NotFoundException("Booking nahi mili"));

        if (!booking.getCustomer().getId().equals(customer.getId())) {
            throw new BadRequestException("Aap sirf apni booking par review de sakte hain");
        }

        UserAccount labour = booking.getLabour();

        Review review = Review.builder()
            .booking(booking)
            .customer(customer)
            .labour(labour)
            .rating(request.getRating())
            .comment(request.getComment() != null ? request.getComment() : "")
            .tagsCsv(reviewMapper.joinTags(request.getTags()))
            .build();

        Review saved = reviewRepository.save(review);

        // Auto-recalculate rating
        Double avg = reviewRepository.calculateAverageRatingForLabour(labour.getId());
        if (avg != null) {
            double rounded = Math.round(avg * 10.0) / 10.0;
            labourProfileRepository.findByUserId(labour.getId()).ifPresent(p -> {
                p.setRating(rounded);
                labourProfileRepository.save(p);
            });
        }

        // Notify Labour
        notificationRepository.save(Notification.builder()
            .user(labour)
            .title("Naya Customer Review Aaya! (" + request.getRating() + "★)")
            .message("Customer ne aapke kaam ko " + request.getRating() + " star rating aur review diya hai.")
            .type("BOOKING")
            .linkUrl("/labour")
            .build());

        log.info("Review created for labourId={} rating={}", labour.getId(), request.getRating());
        return reviewMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsForLabour(Long labourId) {
        return reviewRepository.findByLabourIdOrderByCreatedAtDesc(labourId).stream()
            .map(reviewMapper::toResponse)
            .toList();
    }
}
