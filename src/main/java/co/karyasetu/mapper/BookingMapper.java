package co.karyasetu.mapper;

import co.karyasetu.dto.response.BookingResponse;
import co.karyasetu.model.Booking;
import org.springframework.stereotype.Component;

@Component
public class BookingMapper {

    public BookingResponse toResponse(Booking booking) {
        if (booking == null) {
            return null;
        }
        return BookingResponse.builder()
            .id(booking.getId())
            .bookingNumber(booking.getBookingNumber())
            .customerId(booking.getCustomer() != null ? booking.getCustomer().getId() : null)
            .customerName(booking.getCustomerName() != null ? booking.getCustomerName() : (booking.getCustomer() != null ? booking.getCustomer().getFullName() : ""))
            .customerPhone(booking.getCustomerPhone())
            .labourId(booking.getLabour() != null ? booking.getLabour().getId() : null)
            .labourName(booking.getLabour() != null ? booking.getLabour().getFullName() : "")
            .categoryId(booking.getCategoryId())
            .serviceType(booking.getServiceType())
            .scheduledDate(booking.getScheduledDate())
            .timeSlot(booking.getTimeSlot())
            .serviceAddress(booking.getServiceAddress())
            .city(booking.getCity())
            .pincode(booking.getPincode())
            .problemDescription(booking.getProblemDescription())
            .status(booking.getStatus() != null ? booking.getStatus().name() : "REQUESTED")
            .visitCharge(booking.getVisitCharge())
            .labourRate(booking.getLabourRate())
            .platformFee(booking.getPlatformFee())
            .totalAmount(booking.getTotalAmount())
            .isPaid(booking.isPaid())
            .cancellationReason(booking.getCancellationReason())
            .cancelledBy(booking.getCancelledBy())
            .createdAt(booking.getCreatedAt())
            .updatedAt(booking.getUpdatedAt())
            .build();
    }
}
