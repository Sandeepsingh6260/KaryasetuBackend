package co.karyasetu.controller;

import co.karyasetu.common.ApiResponse;
import co.karyasetu.dto.request.BookingCreateRequest;
import co.karyasetu.dto.request.BookingStatusUpdateRequest;
import co.karyasetu.dto.response.BookingResponse;
import co.karyasetu.model.UserAccount;
import co.karyasetu.security.SecurityUtils;
import co.karyasetu.service.BookingService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;
    private final SecurityUtils securityUtils;

    @PostMapping
    public ResponseEntity<ApiResponse<BookingResponse>> createBooking(
        @Valid @RequestBody BookingCreateRequest request
    ) {
        UserAccount user = securityUtils.getCurrentUser();
        BookingResponse res = bookingService.createBooking(user, request);
        return ResponseEntity.ok(ApiResponse.ok("Booking request safaltapoorvak bhej di gayi hai", res));
    }

    @GetMapping({"/my", "/my-bookings"})
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getMyBookings() {
        UserAccount user = securityUtils.getCurrentUser();
        List<BookingResponse> list = bookingService.getMyBookings(user);
        return ResponseEntity.ok(ApiResponse.ok("Aapki bookings load ho gayi hain", list));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingResponse>> getBookingById(@PathVariable("id") Long id) {
        UserAccount user = securityUtils.getCurrentUser();
        BookingResponse res = bookingService.getBookingById(user, id);
        return ResponseEntity.ok(ApiResponse.ok("Booking details", res));
    }

    @RequestMapping(value = "/{id}/status", method = {org.springframework.web.bind.annotation.RequestMethod.PATCH, org.springframework.web.bind.annotation.RequestMethod.PUT})
    public ResponseEntity<ApiResponse<BookingResponse>> updateStatus(
        @PathVariable("id") Long id,
        @Valid @RequestBody BookingStatusUpdateRequest request
    ) {
        UserAccount user = securityUtils.getCurrentUser();
        BookingResponse res = bookingService.updateBookingStatus(user, id, request);
        return ResponseEntity.ok(ApiResponse.ok("Booking status update ho gaya hai", res));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<BookingResponse>> cancelBooking(
        @PathVariable("id") Long id,
        @RequestParam(value = "reason", required = false) String reason
    ) {
        UserAccount user = securityUtils.getCurrentUser();
        BookingResponse res = bookingService.cancelBooking(user, id, reason);
        return ResponseEntity.ok(ApiResponse.ok("Booking cancel kar di gayi hai", res));
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getAllBookingsAdmin() {
        List<BookingResponse> list = bookingService.getAllBookingsAdmin();
        return ResponseEntity.ok(ApiResponse.ok("All platform bookings", list));
    }
}
