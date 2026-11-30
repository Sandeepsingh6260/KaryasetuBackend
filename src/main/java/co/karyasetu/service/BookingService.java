package co.karyasetu.service;

import co.karyasetu.dto.request.BookingCreateRequest;
import co.karyasetu.dto.request.BookingStatusUpdateRequest;
import co.karyasetu.dto.response.BookingResponse;
import co.karyasetu.model.UserAccount;
import java.util.List;

public interface BookingService {
    BookingResponse createBooking(UserAccount customer, BookingCreateRequest request);
    BookingResponse getBookingById(UserAccount user, Long bookingId);
    List<BookingResponse> getMyBookings(UserAccount user);
    BookingResponse updateBookingStatus(UserAccount user, Long bookingId, BookingStatusUpdateRequest request);
    BookingResponse cancelBooking(UserAccount user, Long bookingId, String reason);
    List<BookingResponse> getAllBookingsAdmin();
}
